package com.example

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.data.Appointment
import com.example.data.Client
import com.example.ui.BarberViewModel
import com.example.ui.FinancialReport
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: BarberViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val allClients by viewModel.allClients.collectAsState()
    val allAppointments by viewModel.allAppointments.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val activeAppointmentsForDay by viewModel.appointmentsForSelectedDate.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedClientForHistory by remember { mutableStateOf<Client?>(null) }
    var appointmentForPayment by remember { mutableStateOf<Appointment?>(null) }
    var appointmentForReschedule by remember { mutableStateOf<Appointment?>(null) }
    var dialogInitialHour by remember { mutableStateOf("10") }
    var dialogInitialMinute by remember { mutableStateOf("00") }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(vertical = 24.dp, horizontal = 20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.ContentCut,
                            contentDescription = "Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Barber Control",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gestão Operacional & Financeira",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Spacer(modifier = Modifier.height(12.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontWeight = FontWeight.SemiBold) },
                    selected = currentTab == 0,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.setTab(0)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding).testTag("nav_dashboard")
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Event, contentDescription = "Agenda") },
                    label = { Text("Agenda de Horários", fontWeight = FontWeight.SemiBold) },
                    selected = currentTab == 1,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.setTab(1)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding).testTag("nav_agenda")
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.People, contentDescription = "Clientes") },
                    label = { Text("Gestão de Clientes", fontWeight = FontWeight.SemiBold) },
                    selected = currentTab == 2,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.setTab(2)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding).testTag("nav_clientes")
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Financeiro") },
                    label = { Text("Relatório Financeiro", fontWeight = FontWeight.SemiBold) },
                    selected = currentTab == 3,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.setTab(3)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding).testTag("nav_financeiro")
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "v1.2.0 • Premium Edition",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("main_scaffold"),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCut,
                                contentDescription = "Barber Logo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Barber Control",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 2.sp
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            },
                            modifier = Modifier.testTag("button_open_drawer")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu Lateral",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("button_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            floatingActionButton = {
                if (currentTab == 1 || currentTab == 2) {
                    FloatingActionButton(
                        onClick = { 
                            dialogInitialHour = "10"
                            dialogInitialMinute = "00"
                            showAddDialog = true 
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_item")
                    ) {
                        Icon(
                            imageVector = if (currentTab == 1) Icons.Default.Add else Icons.Default.PersonAdd,
                            contentDescription = "Adicionar"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (currentTab) {
                    0 -> DashboardTab(
                        viewModel = viewModel,
                        clients = allClients,
                        appointments = allAppointments,
                        onQuickSchedule = {
                            dialogInitialHour = "10"
                            dialogInitialMinute = "00"
                            showAddDialog = true
                        },
                        onOpenPayment = { appt -> appointmentForPayment = appt }
                    )
                    1 -> AgendaTab(
                        viewModel = viewModel,
                        selectedDate = selectedDate,
                        activeAppointments = activeAppointmentsForDay,
                        onOpenPayment = { appt -> appointmentForPayment = appt },
                        onQuickSchedule = { date, hour ->
                            dialogInitialHour = hour
                            dialogInitialMinute = "00"
                            viewModel.selectDate(date)
                            showAddDialog = true
                        },
                        onRescheduleClick = { appt ->
                            appointmentForReschedule = appt
                        }
                    )
                    2 -> ClientesTab(
                        viewModel = viewModel,
                        clients = allClients,
                        appointments = allAppointments,
                        onSelectClientHistory = { client -> selectedClientForHistory = client }
                    )
                    3 -> FinanceiroTab(
                        viewModel = viewModel,
                        appointments = allAppointments
                    )
                }
            }
        }
    }

    // Modal: Novo Agendamento (Novo Cliente rápido acoplado)
    if (showAddDialog || appointmentForReschedule != null) {
        NewAppointmentDialog(
            viewModel = viewModel,
            clients = allClients,
            defaultDate = selectedDate,
            initialHour = dialogInitialHour,
            initialMinute = dialogInitialMinute,
            rescheduleFromAppointment = appointmentForReschedule,
            onDismiss = { 
                showAddDialog = false
                appointmentForReschedule = null
            }
        )
    }

    // Modal: Histórico do Cliente
    selectedClientForHistory?.let { client ->
        ClientHistoryDialog(
            client = client,
            appointments = allAppointments.filter { it.clientId == client.id },
            onDismiss = { selectedClientForHistory = null }
        )
    }

    // Modal: Pix Payment Gate Integration Simulator
    appointmentForPayment?.let { appt ->
        PaymentSimulatorDialog(
            appointment = appt,
            onConfirmPaid = { paymentMode ->
                viewModel.updateAppointmentStatus(appt.id, "Completed")
                viewModel.updateAppointmentPayment(appt.id, paymentMode)
                appointmentForPayment = null
            },
            onDismiss = { appointmentForPayment = null }
        )
    }

    // Modal: Configurações & Integração WhatsApp
    if (showSettingsDialog) {
        SettingsDialog(
            viewModel = viewModel,
            onDismiss = { showSettingsDialog = false }
        )
    }
}

// ---------------------- TAB 0: AGENDA (PREMIUM CALENDAR & SCHEDULER) ----------------------
@Composable
fun AgendaTab(
    viewModel: BarberViewModel,
    selectedDate: Calendar,
    activeAppointments: List<Appointment>,
    onOpenPayment: (Appointment) -> Unit,
    onQuickSchedule: (Calendar, String) -> Unit,
    onRescheduleClick: (Appointment) -> Unit
) {
    var weekOffset by remember { mutableStateOf(0) }
    var calendarViewMode by remember { mutableStateOf(0) } // 0: Semana, 1: Mês
    var appointmentsViewMode by remember { mutableStateOf(0) } // 0: Lista, 1: Linha de Tempo
    val context = LocalContext.current
    
    val allAppointments by viewModel.allAppointments.collectAsState()

    // Monthly navigation states starting centered at the selected date
    var calendarMonth by remember(selectedDate) { mutableStateOf(selectedDate.get(Calendar.MONTH)) }
    var calendarYear by remember(selectedDate) { mutableStateOf(selectedDate.get(Calendar.YEAR)) }

    // Sync when selectedDate changes to different month/year from elsewhere
    LaunchedEffect(selectedDate) {
        calendarMonth = selectedDate.get(Calendar.MONTH)
        calendarYear = selectedDate.get(Calendar.YEAR)
    }

    // Sort active appointments chronologically by date and time
    val sortedAppointments = remember(activeAppointments) {
        activeAppointments.sortedBy { it.dateTimeMillis }
    }

    // Generate week days around active weekOffset
    val calendarStrip = remember(weekOffset) {
        val today = Calendar.getInstance()
        val currentWeekStart = today.clone() as Calendar
        currentWeekStart.set(Calendar.HOUR_OF_DAY, 0)
        currentWeekStart.set(Calendar.MINUTE, 0)
        currentWeekStart.set(Calendar.SECOND, 0)
        currentWeekStart.set(Calendar.MILLISECOND, 0)
        
        val dayOfWeek = currentWeekStart.get(Calendar.DAY_OF_WEEK)
        val diffToMonday = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
        currentWeekStart.add(Calendar.DAY_OF_YEAR, diffToMonday)
        currentWeekStart.add(Calendar.WEEK_OF_YEAR, weekOffset)

        (0..6).map { i ->
            (currentWeekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }
        }
    }

    val monthYearFormat = remember { SimpleDateFormat("MMMM 'de' yyyy", Locale("pt", "BR")) }
    val dayNameFormat = remember { SimpleDateFormat("EEE", Locale("pt", "BR")) }
    val dayNumFormat = remember { SimpleDateFormat("dd", Locale("pt", "BR")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- CUSTOM VIEW TOGGLE (Week/Month View) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Visão Semanal", "Calendário Mensal").forEachIndexed { index, modeText ->
                val isSel = calendarViewMode == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { calendarViewMode = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = modeText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // --- DYNAMIC CALENDAR COMPONENT ---
        if (calendarViewMode == 0) {
            // --- WEEK STRIP CALENDAR VIEW ---
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { weekOffset-- }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Semana Anterior", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = monthYearFormat.format(calendarStrip[0].time).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(onClick = { weekOffset++ }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Próxima Semana", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    calendarStrip.forEach { cal ->
                        val isSelected = cal.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                                cal.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR)
                        val isToday = valIsToday(cal)

                        // Count appointments for this day for quick indicator dots
                        val dayAppts = remember(allAppointments, cal) {
                            allAppointments.filter { appt ->
                                val apptCal = Calendar.getInstance().apply { timeInMillis = appt.dateTimeMillis }
                                apptCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                                        apptCal.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(width = 46.dp, height = 66.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else if (isToday) MaterialTheme.colorScheme.surfaceVariant
                                    else Color.Transparent
                                )
                                .clickable { viewModel.selectDate(cal) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dayNameFormat.format(cal.time).replace(".", "").substring(0, 3).uppercase(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = dayNumFormat.format(cal.time),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                                // Highlight schedules dot
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.onPrimary 
                                            else if (dayAppts.isNotEmpty()) MaterialTheme.colorScheme.primary 
                                            else Color.Transparent
                                        )
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // --- FULL MONTH GRID CALENDAR VIEW ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header month switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            if (calendarMonth == 0) {
                                calendarMonth = 11
                                calendarYear--
                            } else {
                                calendarMonth--
                            }
                        }
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Mês Anterior", tint = MaterialTheme.colorScheme.primary)
                    }
                    
                    val displayMonthLabel = remember(calendarMonth, calendarYear) {
                        val tempCal = Calendar.getInstance().apply {
                            set(Calendar.MONTH, calendarMonth)
                            set(Calendar.YEAR, calendarYear)
                        }
                        monthYearFormat.format(tempCal.time).replaceFirstChar { it.uppercase() }
                    }
                    Text(
                        text = displayMonthLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    IconButton(
                        onClick = {
                            if (calendarMonth == 11) {
                                calendarMonth = 0
                                calendarYear++
                            } else {
                                calendarMonth++
                            }
                        }
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Próximo Mês", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // Month days grids
                val days = remember(calendarMonth, calendarYear) {
                    getMonthGridDates(calendarYear, calendarMonth)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Week letters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("D", "S", "T", "Q", "Q", "S", "S").forEach { letter ->
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Map grid days chunked by week (7 days each)
                    val chunkedWeeks = remember(days) { days.chunked(7) }
                    chunkedWeeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            week.forEach { dayCal ->
                                val isSelected = dayCal.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                                        dayCal.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR)
                                val isCurrentMonth = dayCal.get(Calendar.MONTH) == calendarMonth
                                val isToday = valIsToday(dayCal)

                                // Check appointments count for dots
                                val apptsForDay = remember(allAppointments, dayCal) {
                                    allAppointments.filter { appt ->
                                        val apptCal = Calendar.getInstance().apply { timeInMillis = appt.dateTimeMillis }
                                        apptCal.get(Calendar.YEAR) == dayCal.get(Calendar.YEAR) &&
                                                apptCal.get(Calendar.DAY_OF_YEAR) == dayCal.get(Calendar.DAY_OF_YEAR)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else if (isToday) MaterialTheme.colorScheme.surfaceVariant
                                            else Color.Transparent
                                        )
                                        .clickable { 
                                            viewModel.selectDate(dayCal)
                                        }
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 13.sp
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                    else if (isCurrentMonth) MaterialTheme.colorScheme.onSurface
                                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        )

                                        // Indicators
                                        if (apptsForDay.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 1.dp)
                                            ) {
                                                val completedCount = apptsForDay.count { it.status == "Completed" }
                                                val scheduledCount = apptsForDay.count { it.status == "Scheduled" }
                                                
                                                val dotColor = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    if (scheduledCount > 0) MaterialTheme.colorScheme.primary 
                                                    else Color(0xFF3CD070)
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(dotColor)
                                                )
                                                
                                                if (apptsForDay.size > 1) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(dotColor)
                                                    )
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.height(5.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SUB SECTION: SCHEDULED TIMES FOR SELECTED DATE ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Agendamentos do Dia",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                val formatShortDate = remember { SimpleDateFormat("EEEE, dd/MM", Locale("pt", "BR")) }
                Text(
                    text = formatShortDate.format(selectedDate.time).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // --- APPOINTMENTS APERANCE TOGGLE (List vs Timeline Mode) ---
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(Icons.Default.Menu, Icons.Default.Schedule).forEachIndexed { ind, icon ->
                    val isSel = appointmentsViewMode == ind
                    IconButton(
                        onClick = { appointmentsViewMode = ind },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = if (ind == 0) "Visão Lista" else "Visão Timeline",
                            tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // --- RENDER SELECTED VIEW ---
        if (appointmentsViewMode == 0) {
            // ---- DISPLAY AS CARD LIST ----
            if (activeAppointments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.EventNote,
                            contentDescription = "Sem agendamentos",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Nenhum horário agendado",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Toque em um slot da Linha do Tempo ou no '+' para agendar serviço.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sortedAppointments, key = { it.id }) { appt ->
                        AppointmentItemCard(
                            appointment = appt,
                            onWhatsAppClick = {
                                try {
                                    val url = viewModel.getWhatsAppReminderUrl(appt)
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Número inválido ou WhatsApp indisponível.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onStatusChange = { newStatus ->
                                viewModel.updateAppointmentStatus(appt.id, newStatus)
                            },
                            onPaymentClick = {
                                onOpenPayment(appt)
                            },
                            onDeleteClick = {
                                viewModel.deleteAppointment(appt)
                            },
                            onRescheduleClick = {
                                onRescheduleClick(appt)
                            }
                        )
                    }
                }
            }
        } else {
            // ---- DISPLAY AS INTUITIVE DAILY HOURLY TIMELINE ----
            val workingHours = listOf(
                "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", 
                "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(workingHours) { hourSlot ->
                    // Find appointments starting during this hour block (e.g. 09:15, 09:30, 09:45 etc all map inside 09:00)
                    val apptsForSlot = remember(activeAppointments, hourSlot) {
                        activeAppointments.filter { appt ->
                            val apptCal = Calendar.getInstance().apply { timeInMillis = appt.dateTimeMillis }
                            val apptHour = apptCal.get(Calendar.HOUR_OF_DAY)
                            val slotHourValue = hourSlot.substring(0, 2).toInt()
                            apptHour == slotHourValue
                        }.sortedBy { it.dateTimeMillis }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Hour indicator label
                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .padding(top = 10.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = hourSlot,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (apptsForSlot.isEmpty()) "Livre" else "Reservado",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (apptsForSlot.isEmpty()) Color(0xFF3CD070) else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        }

                        // Right hand: cards list, or a clickable placeholder "Horário Livre"
                        if (apptsForSlot.isNotEmpty()) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                apptsForSlot.forEach { appt ->
                                    AppointmentItemCard(
                                        appointment = appt,
                                        onWhatsAppClick = {
                                            try {
                                                val url = viewModel.getWhatsAppReminderUrl(appt)
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "WhatsApp indisponível.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onStatusChange = { newStatus ->
                                            viewModel.updateAppointmentStatus(appt.id, newStatus)
                                        },
                                        onPaymentClick = {
                                            onOpenPayment(appt)
                                        },
                                        onDeleteClick = {
                                            viewModel.deleteAppointment(appt)
                                        },
                                        onRescheduleClick = {
                                            onRescheduleClick(appt)
                                        }
                                    )
                                }
                            }
                        } else {
                            // Clickable dotted available placeholder card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clickable {
                                        onQuickSchedule(selectedDate, hourSlot.substring(0, 2))
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Pode agendar",
                                            tint = Color(0xFF3CD070).copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Horário Disponível",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Agendar",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getMonthGridDates(year: Int, month: Int): List<Calendar> {
    val grid = mutableListOf<Calendar>()
    val cal = Calendar.getInstance().apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val leadingDays = firstDayOfWeek - 1 // Sunday basic index
    
    val prevMonthCal = cal.clone() as Calendar
    prevMonthCal.add(Calendar.MONTH, -1)
    val maxDaysPrevMonth = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    for (i in leadingDays - 1 downTo 0) {
        val pCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, prevMonthCal.get(Calendar.YEAR))
            set(Calendar.MONTH, prevMonthCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, maxDaysPrevMonth - i)
        }
        grid.add(pCal)
    }
    
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (d in 1..maxDays) {
        val cCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, d)
        }
        grid.add(cCal)
    }
    
    val nextMonthCal = cal.clone() as Calendar
    nextMonthCal.add(Calendar.MONTH, 1)
    var nextDay = 1
    while (grid.size % 7 != 0) {
        val nCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, nextMonthCal.get(Calendar.YEAR))
            set(Calendar.MONTH, nextMonthCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, nextDay++)
        }
        grid.add(nCal)
    }
    
    return grid
}

private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

@Composable
fun AppointmentItemCard(
    appointment: Appointment,
    onWhatsAppClick: () -> Unit,
    onStatusChange: (String) -> Unit,
    onPaymentClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onRescheduleClick: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("pt", "BR")) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("appointment_card_${appointment.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // First Row: Time, Name, Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = timeFormat.format(Date(appointment.dateTimeMillis)),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Text(
                        text = appointment.clientName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when (appointment.status) {
                                "Completed" -> Color(0xFF1E5128)
                                "Canceled" -> Color(0xFF6B1D1D)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = when (appointment.status) {
                            "Completed" -> "Realizado"
                            "Canceled" -> "Cancelado"
                            else -> "Agendado"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Second Row: Service & Value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = appointment.serviceType,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (appointment.notes.isNotEmpty()) {
                        Text(
                            text = "Nota: ${appointment.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
                Text(
                    text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", appointment.price)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            // Quick Actions: WhatsApp reminder, change status, collect payment
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // WhatsApp & Delete Action group
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onWhatsAppClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("btn_whatsapp_${appointment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "WhatsApp",
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onDeleteClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remover",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (appointment.status == "Canceled") {
                        IconButton(
                            onClick = onRescheduleClick,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_reschedule_${appointment.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Reagendar",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Business flow Actions Group
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (appointment.status == "Scheduled") {
                        Button(
                            onClick = { onStatusChange("Canceled") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Cancelar", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        }

                        Button(
                            onClick = onPaymentClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("btn_checkout_${appointment.id}")
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = "Pagar", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cobrar", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold))
                        }
                    } else if (appointment.status == "Completed") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Pago", tint = Color(0xFF3CD070), modifier = Modifier.size(16.dp))
                            Text(
                                text = "Pago via ${appointment.paymentMethod}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF3CD070)
                            )
                        }
                    } else if (appointment.status == "Canceled") {
                        Text(
                            text = "Cancelado",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// ---------------------- TAB 1: CLIENTES (CUSTOMERS LIST & PROFILES) ----------------------
@Composable
fun ClientesTab(
    viewModel: BarberViewModel,
    clients: List<Client>,
    appointments: List<Appointment>,
    onSelectClientHistory: (Client) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredClients = remember(clients, searchQuery) {
        if (searchQuery.isEmpty()) clients
        else clients.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.phone.contains(searchQuery)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Fichas de Clientes",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar cliente por nome ou celular...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Pesquisar") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("client_search_input"),
            shape = RoundedCornerShape(10.dp)
        )

        if (filteredClients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isEmpty()) "Nenhum cliente cadastrado ainda." else "Nenhum cliente correspondente.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredClients, key = { it.id }) { client ->
                    val clientAppts = remember(appointments, client.id) {
                        appointments.filter { it.clientId == client.id }
                    }
                    val totalPaid = remember(clientAppts) {
                        clientAppts.filter { it.status == "Completed" }.sumOf { it.price }
                    }
                    val completedCount = remember(clientAppts) {
                        clientAppts.count { it.status == "Completed" }
                    }

                    ClientItemCard(
                        client = client,
                        totalPaid = totalPaid,
                        completedCount = completedCount,
                        onHistoryClick = { onSelectClientHistory(client) },
                        onDeleteClick = { viewModel.deleteClient(client) }
                    )
                }
            }
        }
    }
}

@Composable
fun ClientItemCard(
    client: Client,
    totalPaid: Double,
    completedCount: Int,
    onHistoryClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onHistoryClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = client.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatPhoneDisplay(client.phone),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (client.notes.isNotEmpty()) {
                    Text(
                        text = client.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$completedCount serviços realizados",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(modifier = Modifier.size(4.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.outline))
                    Text(
                        text = "Total: R$ ${String.format(Locale("pt", "BR"), "%.2f", totalPaid)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF3CD070)
                    )
                }
            }

            Row {
                IconButton(onClick = onHistoryClick) {
                    Icon(Icons.Default.History, contentDescription = "Histórico", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                }
            }
        }
    }
}

// ---------------------- TAB 2: FINANCEIRO (MONTHLY STATS & EARNINGS) ----------------------
@Composable
fun FinanceiroTab(
    viewModel: BarberViewModel,
    appointments: List<Appointment>
) {
    val currentCalendar = Calendar.getInstance()
    var selectedMonth by remember { mutableStateOf(currentCalendar.get(Calendar.MONTH)) }
    var selectedYear by remember { mutableStateOf(currentCalendar.get(Calendar.YEAR)) }

    val reportState = remember(selectedMonth, selectedYear, appointments) {
        viewModel.getFinancialReportForMonth(selectedMonth, selectedYear)
    }

    val monthsList = listOf(
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Relatório Financeiro",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // --- FILTER SELECTOR ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Período de Análise", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${monthsList[selectedMonth]} de $selectedYear",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                if (selectedMonth == 0) {
                                    selectedMonth = 11
                                    selectedYear--
                                } else {
                                    selectedMonth--
                                }
                            }
                        ) {
                            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Mês Anterior")
                        }

                        IconButton(
                            onClick = {
                                if (selectedMonth == 11) {
                                    selectedMonth = 0
                                    selectedYear++
                                } else {
                                    selectedMonth++
                                }
                            }
                        ) {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Mês Seguinte")
                        }
                    }
                }
            }
        }

        // --- OVERVIEW CARDS ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132F1E))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = "Faturamento", tint = Color(0xFF3CD070))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Recebido (Realizado)", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA5DDB5))
                        Text(
                            text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", reportState.totalEarnings)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF3CD070)
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = "Projetado", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Projetado (Agendado)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "R$ ${String.format(Locale("pt", "BR"), "%.2f", reportState.projectedEarnings)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // --- APPOINTMENTS SUMMARY STATS ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sumário dos Serviços",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Serviços Realizados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${reportState.completedCount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Serviços Agendados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${reportState.scheduledCount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Serviços Cancelados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${reportState.canceledCount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tratamento Favorito", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(reportState.topService, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // --- BILLING BY PAYMENT METHOD ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Faturamento por Forma de Pagamento",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    PaymentMethodRow("Pix (Automático)", reportState.pixEarnings, reportState.totalEarnings, Color(0xFF3CD070))
                    PaymentMethodRow("Cartão de Crédito", reportState.creditEarnings, reportState.totalEarnings, Color(0xFFB57C3D))
                    PaymentMethodRow("Cartão de Débito", reportState.debitEarnings, reportState.totalEarnings, Color(0xFFD4A34F))
                    PaymentMethodRow("Dinheiro em Espécie", reportState.cashEarnings, reportState.totalEarnings, Color(0xFF8A939C))
                }
            }
        }

        // --- MONTHLY TRANSACTION LOGS ---
        item {
            Text(
                text = "Histórico de Entradas",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        val completedOfThisMonth = reportState.monthlyAppointments.filter { it.status == "Completed" }
        if (completedOfThisMonth.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        text = "Nenhuma transação concluída neste mês de referência.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(completedOfThisMonth) { appt ->
                TransactionCardRow(appt)
            }
        }
    }
}

@Composable
fun PaymentMethodRow(name: String, amount: Double, total: Double, accentColor: Color) {
    val percentage = if (total > 0) (amount / total).toFloat() else 0f
    
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("R$ ${String.format(Locale("pt", "BR"), "%.2f", amount)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = accentColor,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun TransactionCardRow(appointment: Appointment) {
    val dateFormat = remember { SimpleDateFormat("dd/MM", Locale("pt", "BR")) }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF132F1E)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dateFormat.format(Date(appointment.dateTimeMillis)),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF3CD070))
                    )
                }
                Column {
                    Text(appointment.clientName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Text(appointment.serviceType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+ R$ ${String.format(Locale("pt", "BR"), "%.2f", appointment.price)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF3CD070)
                )
                Text(
                    text = appointment.paymentMethod,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ---------------------- MODAL: CADASTRO COM NOVO AGENDAMENTO RÁPIDO ----------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewAppointmentDialog(
    viewModel: BarberViewModel,
    clients: List<Client>,
    defaultDate: Calendar,
    initialHour: String = "10",
    initialMinute: String = "00",
    rescheduleFromAppointment: Appointment? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val allAppointments by viewModel.allAppointments.collectAsState()

    var searchClientQuery by remember { mutableStateOf(rescheduleFromAppointment?.clientName ?: "") }
    var clientPhone by remember { mutableStateOf(rescheduleFromAppointment?.clientPhone ?: "") }
    var selectedClient by remember {
        mutableStateOf(
            rescheduleFromAppointment?.let { appt ->
                clients.find { it.id == appt.clientId }
            }
        )
    }

    // Helper functions
    fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    val initialCal = remember {
        if (rescheduleFromAppointment != null) {
            Calendar.getInstance().apply { timeInMillis = rescheduleFromAppointment.dateTimeMillis }
        } else {
            defaultDate.clone() as Calendar
        }
    }
    
    val initialHrString = remember {
        if (rescheduleFromAppointment != null) {
            val cal = Calendar.getInstance().apply { timeInMillis = rescheduleFromAppointment.dateTimeMillis }
            String.format("%02d", cal.get(Calendar.HOUR_OF_DAY))
        } else {
            initialHour
        }
    }

    val initialMinString = remember {
        if (rescheduleFromAppointment != null) {
            val cal = Calendar.getInstance().apply { timeInMillis = rescheduleFromAppointment.dateTimeMillis }
            String.format("%02d", cal.get(Calendar.MINUTE))
        } else {
            initialMinute
        }
    }

    var serviceType by remember { mutableStateOf(rescheduleFromAppointment?.serviceType ?: "") }
    var priceInput by remember { mutableStateOf(rescheduleFromAppointment?.price?.toString() ?: "") }
    var hourInput by remember { mutableStateOf(initialHrString) }
    var minuteInput by remember { mutableStateOf(initialMinString) }
    var selectedCalendarDate by remember { mutableStateOf(initialCal) }
    var dayOffsetInput by remember {
        val offset = if (rescheduleFromAppointment != null) {
            when {
                isSameDay(initialCal, defaultDate) -> 0
                isSameDay(initialCal, (defaultDate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }) -> 1
                isSameDay(initialCal, (defaultDate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 2) }) -> 2
                else -> -1
            }
        } else {
            0
        }
        mutableStateOf(offset)
    }
    var notesInput by remember { mutableStateOf(rescheduleFromAppointment?.notes ?: "") }

    val filteredDropdownClients = remember(clients, searchClientQuery) {
        if (searchClientQuery.isEmpty()) emptyList()
        else clients.filter { it.name.contains(searchClientQuery, ignoreCase = true) }
    }

    val showDatePicker = {
        android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val newCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                selectedCalendarDate = newCal
                
                val check0 = (defaultDate.clone() as Calendar)
                val check1 = (defaultDate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val check2 = (defaultDate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 2) }
                
                dayOffsetInput = when {
                    isSameDay(newCal, check0) -> 0
                    isSameDay(newCal, check1) -> 1
                    isSameDay(newCal, check2) -> 2
                    else -> -1
                }
            },
            selectedCalendarDate.get(Calendar.YEAR),
            selectedCalendarDate.get(Calendar.MONTH),
            selectedCalendarDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val showTimePicker = {
        val currentHour = hourInput.toIntOrNull() ?: 10
        val currentMinute = minuteInput.toIntOrNull() ?: 0
        android.app.TimePickerDialog(
            context,
            { _, hourOfDay, min ->
                hourInput = String.format("%02d", hourOfDay)
                minuteInput = String.format("%02d", min)
            },
            currentHour,
            currentMinute,
            true
        ).show()
    }

    val conflictAppointment = remember(selectedCalendarDate, hourInput, minuteInput, allAppointments) {
        val finalHr = hourInput.toIntOrNull()
        val finalMin = minuteInput.toIntOrNull()
        if (finalHr == null || finalMin == null) null
        else {
            val targetStart = (selectedCalendarDate.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, finalHr)
                set(Calendar.MINUTE, finalMin)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            
            allAppointments.find { appt ->
                appt.id != rescheduleFromAppointment?.id && appt.status != "Canceled" && appt.dateTimeMillis == targetStart
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("dialog_new_appointment"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = if (rescheduleFromAppointment != null) "Reagendar Horário ✂️" else "Agendar Horário ✂️",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Cadastre um agendamento rápido. Se o cliente não existir, ele é cadastrado automaticamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // --- CLIENT DETAILS (AUTOCOMPLETE OR CREATE) ---
                item {
                    Text("Dados do Cliente", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }

                item {
                    OutlinedTextField(
                        value = searchClientQuery,
                        onValueChange = {
                            searchClientQuery = it
                            if (selectedClient != null && selectedClient?.name != it) {
                                selectedClient = null
                            }
                        },
                        label = { Text("Nome do Cliente") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_client_name"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                }

                // Autocomplete dropdown suggestions
                if (filteredDropdownClients.isNotEmpty() && selectedClient == null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column {
                                filteredDropdownClients.take(3).forEach { suggest ->
                                    DropdownMenuItem(
                                        text = { Text("${suggest.name} (${formatPhoneDisplay(suggest.phone)})") },
                                        onClick = {
                                            selectedClient = suggest
                                            searchClientQuery = suggest.name
                                            clientPhone = suggest.phone
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        label = { Text("WhatsApp (com DDD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_client_phone"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        placeholder = { Text("Ex: 11999999999") }
                    )
                }

                // --- SERVICE DETAILS ---
                item {
                    Text("Detalhes de Serviço", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }

                item {
                    var expandedServices by remember { mutableStateOf(false) }
                    val mockPresets = listOf("Corte degradê", "Barba clássica", "Cabelo e Barba combo", "Sobrancelha", "Selagem Térmica")
                    
                    ExposedDropdownMenuBox(
                        expanded = expandedServices,
                        onExpandedChange = { expandedServices = !expandedServices }
                    ) {
                        OutlinedTextField(
                            value = serviceType,
                            onValueChange = { serviceType = it },
                            label = { Text("Serviço") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("input_service_type"),
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedServices) }
                        )

                        ExposedDropdownMenu(
                            expanded = expandedServices,
                            onDismissRequest = { expandedServices = false }
                        ) {
                            mockPresets.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        serviceType = item
                                        expandedServices = false
                                        // Auto-fill pricing for speed registration
                                        priceInput = when (item) {
                                            "Corte degradê" -> "50.00"
                                            "Barba clássica" -> "35.00"
                                            "Cabelo e Barba combo" -> "75.00"
                                            "Sobrancelha" -> "15.00"
                                            else -> "100.00"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Preço (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_price"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                }

                // --- DATE & TIME ---
                item {
                    Text("Dia e Horário", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Hoje", "Amanhã", "D+2").forEachIndexed { index, label ->
                            val active = dayOffsetInput == index
                            Button(
                                onClick = { 
                                    dayOffsetInput = index 
                                    selectedCalendarDate = (defaultDate.clone() as Calendar).apply {
                                        add(Calendar.DAY_OF_YEAR, index)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.3f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }

                        val activeCustom = dayOffsetInput == -1
                        Button(
                            onClick = { showDatePicker() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeCustom) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                                contentColor = if (activeCustom) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Today, contentDescription = "Calendário", modifier = Modifier.size(14.dp))
                                Text("Mais...", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    val formatDisplay = remember { SimpleDateFormat("EEEE, dd/MM/yyyy", Locale("pt", "BR")) }
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (conflictAppointment != null) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                             else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker() },
                        border = if (conflictAppointment != null) BorderStroke(1.dp, MaterialTheme.colorScheme.error) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Today, 
                                    contentDescription = "Data", 
                                    tint = if (conflictAppointment != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text("Data Selecionada (Toque para alterar)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = formatDisplay.format(selectedCalendarDate.time).replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (conflictAppointment != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Icon(Icons.Default.Edit, contentDescription = "Editar data", tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = hourInput,
                            onValueChange = { hourInput = it },
                            label = { Text("Hora") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = {
                                IconButton(onClick = { showTimePicker() }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Escolher Hora", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        OutlinedTextField(
                            value = minuteInput,
                            onValueChange = { minuteInput = it },
                            label = { Text("MinUTO") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = {
                                IconButton(onClick = { showTimePicker() }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Escolher Minuto", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }

                if (conflictAppointment != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("appointment_conflict_warning"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Conflito",
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Column {
                                    Text(
                                        text = "Horário Ocupado! ⚠️",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = "Já existe um agendamento com ${conflictAppointment!!.clientName} para o serviço \"${conflictAppointment!!.serviceType}\" neste horário. Por favor, escolha outra data ou horário.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Observações") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        maxLines = 2
                    )
                }

                // --- SAVE ACTIONS ---
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Fechar")
                        }

                        val canSave = searchClientQuery.isNotBlank() && conflictAppointment == null
                        Button(
                            onClick = {
                                if (!canSave) {
                                    return@Button
                                }
                                val rawPrice = priceInput.toDoubleOrNull() ?: 0.0
                                val finalHr = hourInput.toIntOrNull() ?: 10
                                val finalMin = minuteInput.toIntOrNull() ?: 0

                                // Calculate Millis target relative to selectedCalendarDate
                                val appointDate = (selectedCalendarDate.clone() as Calendar).apply {
                                    set(Calendar.HOUR_OF_DAY, finalHr)
                                    set(Calendar.MINUTE, finalMin)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }

                                if (rescheduleFromAppointment != null) {
                                    val updatedAppt = rescheduleFromAppointment.copy(
                                        dateTimeMillis = appointDate.timeInMillis,
                                        serviceType = serviceType.ifBlank { "Corte Geral" },
                                        price = rawPrice,
                                        notes = notesInput,
                                        status = "Scheduled",
                                        paymentMethod = "Pendente"
                                    )
                                    viewModel.updateAppointment(updatedAppt)
                                    onDismiss()
                                } else {
                                    // Quick profile registration workflow
                                    if (selectedClient != null) {
                                        viewModel.scheduleAppointment(
                                            clientId = selectedClient!!.id,
                                            clientName = selectedClient!!.name,
                                            clientPhone = clientPhone.ifBlank { selectedClient!!.phone },
                                            dateTimeMillis = appointDate.timeInMillis,
                                            serviceType = serviceType.ifBlank { "Corte Geral" },
                                            price = rawPrice,
                                            notes = notesInput
                                        )
                                        onDismiss()
                                    } else {
                                        viewModel.registerClient(
                                            name = searchClientQuery,
                                            phone = clientPhone.ifBlank { "11999999999" },
                                            notes = "Cadastrado pelo agendador rápido"
                                        ) { registered ->
                                            viewModel.scheduleAppointment(
                                                clientId = registered.id,
                                                clientName = registered.name,
                                                clientPhone = registered.phone,
                                                dateTimeMillis = appointDate.timeInMillis,
                                                serviceType = serviceType.ifBlank { "Corte Geral" },
                                                price = rawPrice,
                                                notes = notesInput
                                            )
                                        }
                                        onDismiss()
                                    }
                                }
                            },
                            enabled = canSave,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canSave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                contentColor = if (canSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("btn_save_appointment"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (rescheduleFromAppointment != null) "Reagendar" else "Agendar",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- MODAL: HISTÓRICO DE SERVIÇOS ----------------------
@Composable
fun ClientHistoryDialog(
    client: Client,
    appointments: List<Appointment>,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale("pt", "BR")) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("dialog_client_history"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Ficha & Histórico",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                )

                Column {
                    Text(client.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text(formatPhoneDisplay(client.phone), color = MaterialTheme.colorScheme.primary)
                    if (client.notes.isNotEmpty()) {
                        Text(
                            text = "Anotação: ${client.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                Text(
                    text = "Histórico de Cortes & Serviços",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (appointments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sem serviços registrados para este cliente.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(appointments) { appt ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(appt.serviceType, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(dateFormat.format(Date(appt.dateTimeMillis)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("R$ ${String.format(Locale("pt", "BR"), "%.2f", appt.price)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = when(appt.status) {
                                                "Completed" -> "Concluído"
                                                "Canceled" -> "Cancelado"
                                                else -> "Agendado"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = when(appt.status) {
                                                "Completed" -> Color(0xFF3CD070)
                                                "Canceled" -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Fechar")
                }
            }
        }
    }
}

// ---------------------- MODAL: PAYMENTS SYSTEM SIMULATION HUB (PIX CALLBACK) ----------------------
@Composable
fun PaymentSimulatorDialog(
    appointment: Appointment,
    onConfirmPaid: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isSimulatingApproval by remember { mutableStateOf(false) }
    var selectPaymentMode by remember { mutableStateOf("Pix") }
    
    // Virtual Pix Code generator (dynamic representation of integrated Pix)
    val randomHash = remember { "00020101021226830014br.gov.bcb.pix0136bfb7dc5d-" + (1000..9999).random() + "5dfa14" }
    val simulatedPixCopyPasteCode = remember(appointment) {
        "00020101021226830014br.gov.bcb.pix0136${randomHash}5204000053039865405${String.format(Locale.US, "%.2f", appointment.price)}5802BR5920BarbaControlGateway6009SaoPaulo62070503***6304CA21"
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("dialog_payment_checkout"),
            border = BorderStroke(1.dp, Color(0xFFD4A34F))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.CreditCard,
                    contentDescription = "Pagamento",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )

                Text(
                    text = "Checkout de Pagamento integrado",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(appointment.clientName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(appointment.serviceType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Valor: R$ ${String.format(Locale("pt", "BR"), "%.2f", appointment.price)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    )
                }

                // Selector for dynamic modes
                Text(
                    "Selecione o meio de checkout:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Pix", "Cartão Crédito", "Dinheiro").forEach { mode ->
                        val isSel = selectPaymentMode == mode
                        Button(
                            onClick = { selectPaymentMode = mode },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(mode, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                if (selectPaymentMode == "Pix") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Código Pix Copia e Cola Gerado:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = simulatedPixCopyPasteCode,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(8.dp)
                                .clickable {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(android.content.ClipData.newPlainText("Copia e Cola", simulatedPixCopyPasteCode))
                                    Toast.makeText(context, "Chave Pix copiada!", Toast.LENGTH_SHORT).show()
                                }
                        )

                        Text(
                            text = "⏳ Integrado: Aguardando callback do banco...",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        )
                    }
                } else if (selectPaymentMode == "Cartão Crédito") {
                    Text(
                        text = "Máquina integrada configurada nos padrões Stone/Cielo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "Registro de fluxo em dinheiro físico.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            isSimulatingApproval = true
                            onConfirmPaid(selectPaymentMode)
                            Toast.makeText(context, "Pagamento confirmado com sucesso!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3CD070),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("btn_simulate_pix_webhook"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Simular")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Confirmar Pago")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    viewModel: BarberViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val template by viewModel.whatsappTemplate.collectAsState()
    val shopName by viewModel.barberName.collectAsState()
    val integrationActive by viewModel.whatsappIntegration.collectAsState()

    var tempTemplate by remember { mutableStateOf(template) }
    var tempShopName by remember { mutableStateOf(shopName) }
    var tempIntegration by remember { mutableStateOf(integrationActive) }
    var syncResultText by remember { mutableStateOf("") }
    var isSyncing by remember { mutableStateOf(false) }

    // Runtime Permission Launcher for contacts
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        tempIntegration = isGranted
        viewModel.saveSettings(tempTemplate, tempShopName, isGranted)
        if (isGranted) {
            Toast.makeText(context, "Acesso aos contatos autorizado! ✨", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Acesso aos contatos não autorizado.", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("settings_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configurações",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Configurações Globais",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Scrollable content inside
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Section 1: Barbearia Name
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Identidade da Barbearia",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = tempShopName,
                                onValueChange = { tempShopName = it },
                                label = { Text("Nome da Barbearia") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("input_shop_name")
                            )
                        }
                    }

                    // Section 2: WhatsApp Integration Switch and Contact Sync
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContactPhone,
                                        contentDescription = "Contatos",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Acesso ao WhatsApp",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Sincronizar dados de contatos",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Switch(
                                    checked = tempIntegration,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            // Check and request permission
                                            val hasPermission = ContextCompat.checkSelfPermission(
                                                context,
                                                android.Manifest.permission.READ_CONTACTS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            
                                            if (hasPermission) {
                                                tempIntegration = true
                                                viewModel.saveSettings(tempTemplate, tempShopName, true)
                                            } else {
                                                requestPermissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                                            }
                                        } else {
                                            tempIntegration = false
                                            viewModel.saveSettings(tempTemplate, tempShopName, false)
                                        }
                                    }
                                )
                            }

                            if (tempIntegration) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                        .padding(8.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "✓ Permissão Concedida! Seu app está conectado.",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Agora o Barber Control pode acessar a agenda do celular para importar clientes do WhatsApp automaticamente.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        isSyncing = true
                                        syncResultText = ""
                                        viewModel.importDeviceContacts { count ->
                                            isSyncing = false
                                            syncResultText = "✓ Sucesso! $count clientes do WhatsApp importados!"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("btn_sync_contacts"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    enabled = !isSyncing
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sincronizando...", style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        Icon(Icons.Default.Sync, contentDescription = "Sincronizar", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Importar Contatos do WhatsApp", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }

                                if (syncResultText.isNotEmpty()) {
                                    Text(
                                        text = syncResultText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF3CD070),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Section 3: WhatsApp Custom Template
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Modelo do Lembrete (WhatsApp)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = tempTemplate,
                                onValueChange = { tempTemplate = it },
                                label = { Text("Mensagem de Envio") },
                                minLines = 4,
                                maxLines = 8,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("input_msg_template")
                            )

                            // Tag Helper Chips for dynamic inserting
                            Text(
                                text = "Variáveis dinâmicas (Toque para inserir):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val placeholders = listOf(
                                "{cliente}" to "Cliente",
                                "{data}" to "Data",
                                "{hora}" to "Hora",
                                "{servico}" to "Serviço",
                                "{preco}" to "Preço",
                                "{barbearia}" to "Barbearia"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().height(100.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val rows = placeholders.chunked(3)
                                    items(rows) { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            rowItems.forEach { (tag, label) ->
                                                SuggestionChip(
                                                    onClick = {
                                                        tempTemplate += " $tag"
                                                    },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Action controls at bottom of dialog
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Sair")
                    }

                    Button(
                        onClick = {
                            viewModel.saveSettings(tempTemplate, tempShopName, tempIntegration)
                            Toast.makeText(context, "Configurações salvas! ✓", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("btn_save_settings_config"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Salvar")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salvar")
                    }
                }
            }
        }
    }
}

// --- ENCAPSULATED UTILITIES ---
private fun valIsToday(cal: Calendar): Boolean {
    val today = Calendar.getInstance()
    return cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
}

private fun formatPhoneDisplay(phone: String): String {
    val digits = phone.replace(Regex("[^0-9]"), "")
    return if (digits.length == 11) {
        "(${digits.substring(0, 2)}) ${digits.substring(2, 7)}-${digits.substring(7)}"
    } else if (digits.length == 10) {
        "(${digits.substring(0, 2)}) ${digits.substring(2, 6)}-${digits.substring(6)}"
    } else {
        phone
    }
}

// ---------------------- TAB 0: DASHBOARD (HOME SCREEN) ----------------------
@Composable
fun DashboardTab(
    viewModel: BarberViewModel,
    clients: List<Client>,
    appointments: List<Appointment>,
    onQuickSchedule: () -> Unit,
    onOpenPayment: (Appointment) -> Unit
) {
    val todayCal = remember { Calendar.getInstance() }
    val context = LocalContext.current
    
    // Greeting depending on time of day
    val hourOfDay = todayCal.get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hourOfDay < 12 -> "Bom dia"
        hourOfDay < 18 -> "Boa tarde"
        else -> "Boa noite"
    }

    // Filter appointments for today
    val todayAppointments = remember(appointments) {
        appointments.filter { appt ->
            val apptCal = Calendar.getInstance().apply { timeInMillis = appt.dateTimeMillis }
            apptCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                    apptCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
        }
    }

    // Calculations
    val activeToday = todayAppointments.filter { it.status != "Canceled" }
    val completedToday = todayAppointments.filter { it.status == "Completed" }
    val scheduledToday = todayAppointments.filter { it.status == "Scheduled" }

    val confirmedEarnings = completedToday.sumOf { it.price }
    val projectedEarnings = scheduledToday.sumOf { it.price }

    // Next Client (Scheduled and not passed time by more than 10 mins)
    val nextAppointment = remember(todayAppointments) {
        val nowMillis = System.currentTimeMillis()
        todayAppointments
            .filter { it.status == "Scheduled" && it.dateTimeMillis >= nowMillis - 10 * 60 * 1000 }
            .minByOrNull { it.dateTimeMillis }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$greeting, Profissional! 👋",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Barbeiro Principal",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    val sdf = remember { SimpleDateFormat("dd 'de' MMMM", Locale("pt", "BR")) }
                    Text(
                        text = sdf.format(todayCal.time),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // --- KPI GRID (2x2) ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "Agenda de Hoje",
                        value = "${activeToday.size} agendados",
                        icon = Icons.Default.Event,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Total Clientes",
                        value = "${clients.size} ativos",
                        icon = Icons.Default.People,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "Caixa Confirmado",
                        value = String.format(Locale("pt", "BR"), "R$ %.2f", confirmedEarnings),
                        icon = Icons.Default.MonetizationOn,
                        containerColor = Color(0xFF3CD070).copy(alpha = 0.15f),
                        contentColor = Color(0xFF2E8A4A),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Pendente Estimado",
                        value = String.format(Locale("pt", "BR"), "R$ %.2f", projectedEarnings),
                        icon = Icons.Default.Schedule,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- NEXT APPOINTMENT / PRÓXIMO CLIENTE ---
        item {
            Text(
                text = "Próximo Agendamento",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (nextAppointment != null) {
            item {
                val formatTime = remember { SimpleDateFormat("HH:mm", Locale("pt", "BR")) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_next_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = "Horário",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = formatTime.format(Date(nextAppointment.dateTimeMillis)),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = nextAppointment.serviceType,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = nextAppointment.clientName.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nextAppointment.clientName,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatPhoneDisplay(nextAppointment.clientPhone),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            Text(
                                text = String.format(Locale("pt", "BR"), "R$ %.2f", nextAppointment.price),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Actions for next client
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://wa.me/55${nextAppointment.clientPhone}")
                                    )
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        // fallback
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Zap", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Lembrete Zap", fontSize = 11.sp)
                            }

                            Button(
                                onClick = { onOpenPayment(nextAppointment) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Concluir", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pagar e Encerrar", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Sem pendências",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                "Tudo em dia! Sem agendamentos pendentes por agora.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // --- QUICK ACTIONS SHORTCUTS ---
        item {
            Text(
                text = "Atalhos Rápidos",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShortcutButton(
                    title = "Agendar",
                    icon = Icons.Default.Add,
                    onClick = onQuickSchedule,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )

                ShortcutButton(
                    title = "Ver Agenda",
                    icon = Icons.Default.Event,
                    onClick = { viewModel.setTab(1) },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )

                ShortcutButton(
                    title = "Financeiro",
                    icon = Icons.Default.TrendingUp,
                    onClick = { viewModel.setTab(3) },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- TODAY'S PENDING LIST ---
        item {
            Text(
                text = "Mais Hoje (${scheduledToday.size} pendentes)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (scheduledToday.isEmpty()) {
            item {
                Text(
                    text = "Nenhum outro compromisso pendente hoje.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        } else {
            items(scheduledToday) { appt ->
                val formatTime = remember { SimpleDateFormat("HH:mm", Locale("pt", "BR")) }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = formatTime.format(Date(appt.dateTimeMillis)),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = appt.clientName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = appt.serviceType,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = String.format(Locale("pt", "BR"), "R$ %.2f", appt.price),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { onOpenPayment(appt) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Marcar completo",
                                    tint = Color(0xFF3CD070),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color.White.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (contentColor == MaterialTheme.colorScheme.onSurface) MaterialTheme.colorScheme.primary else contentColor
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.7f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = contentColor
                )
            }
        }
    }
}

@Composable
fun ShortcutButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor
            )
        }
    }
}
