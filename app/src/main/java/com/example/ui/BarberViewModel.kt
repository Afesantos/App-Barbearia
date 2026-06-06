package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Appointment
import com.example.data.BarberDatabase
import com.example.data.BarberRepository
import com.example.data.Client
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BarberViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BarberRepository
    val allClients: StateFlow<List<Client>>
    val allAppointments: StateFlow<List<Appointment>>

    // SharedPreferences for Barber settings
    private val sharedPrefs = application.getSharedPreferences("barber_settings_prefs", Context.MODE_PRIVATE)

    private val _whatsappTemplate = MutableStateFlow(
        sharedPrefs.getString(
            "whatsapp_template",
            "Olá, *{cliente}*! ✂️\n\nConfirmando seu agendamento na *{barbearia}*:\n📅 Dia: *{data}*\n⏰ Hora: *{hora}*\n💈 Serviço: *{servico}*\n💵 Valor: *R$ {preco}*\n\nCaso precise reagendar, avise com antecedência. Estamos te esperando!"
        ) ?: ""
    )
    val whatsappTemplate: StateFlow<String> = _whatsappTemplate.asStateFlow()

    private val _barberName = MutableStateFlow(
        sharedPrefs.getString("barber_name", "Barber Control") ?: "Barber Control"
    )
    val barberName: StateFlow<String> = _barberName.asStateFlow()

    private val _whatsappIntegration = MutableStateFlow(
        sharedPrefs.getBoolean("whatsapp_integration", false)
    )
    val whatsappIntegration: StateFlow<Boolean> = _whatsappIntegration.asStateFlow()

    // UI States
    private val _selectedDate = MutableStateFlow<Calendar>(Calendar.getInstance())
    val selectedDate: StateFlow<Calendar> = _selectedDate.asStateFlow()

    private val _currentTab = MutableStateFlow(0) // 0: Agenda, 1: Clientes, 2: Financeiro
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    // Filtered lists
    val appointmentsForSelectedDate: StateFlow<List<Appointment>>

    init {
        val database = BarberDatabase.getDatabase(application)
        repository = BarberRepository(database.barberDao())

        allClients = repository.allClients.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allAppointments = repository.allAppointments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Combine selectedDate & allAppointments to filter appointments for the day
        appointmentsForSelectedDate = _selectedDate
            .combine(allAppointments) { selectedCal, appointments ->
                appointments.filter { appt ->
                    val apptCal = Calendar.getInstance().apply { timeInMillis = appt.dateTimeMillis }
                    apptCal.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
                            apptCal.get(Calendar.DAY_OF_YEAR) == selectedCal.get(Calendar.DAY_OF_YEAR)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Seed initial data if database is empty to provide a beautiful premium visual experience
        viewModelScope.launch {
            repository.allClients.first().let { list ->
                if (list.isEmpty()) {
                    seedInitialData()
                }
            }
        }
    }

    fun selectDate(calendar: Calendar) {
        _selectedDate.value = calendar
    }

    fun setTab(index: Int) {
        _currentTab.value = index
    }

    // Fast Register Client
    fun registerClient(name: String, phone: String, notes: String = "", onComplete: (Client) -> Unit = {}) {
        viewModelScope.launch {
            val normalizedPhone = phone.replace(Regex("[^0-9]"), "")
            val existing = repository.getClientByPhone(normalizedPhone)
            if (existing != null) {
                onComplete(existing)
            } else {
                val newClient = Client(name = name, phone = normalizedPhone, notes = notes)
                val id = repository.insertClient(newClient)
                onComplete(newClient.copy(id = id.toInt()))
            }
        }
    }

    // Schedule an appointment
    fun scheduleAppointment(
        clientId: Int,
        clientName: String,
        clientPhone: String,
        dateTimeMillis: Long,
        serviceType: String,
        price: Double,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val appt = Appointment(
                clientId = clientId,
                clientName = clientName,
                clientPhone = clientPhone,
                dateTimeMillis = dateTimeMillis,
                serviceType = serviceType,
                price = price,
                status = "Scheduled",
                paymentMethod = "Pendente",
                notes = notes
            )
            repository.insertAppointment(appt)
        }
    }

    // Update appointment
    fun updateAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.updateAppointment(appointment)
        }
    }

    // Quick Action: Update Status (Scheduled -> Completed / Canceled)
    fun updateAppointmentStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updateAppointmentStatus(id, status)
            if (status == "Completed") {
                // Default to Pix payment if transitioning to completed but payment not set
                val appt = repository.getAppointmentById(id)
                if (appt != null && (appt.paymentMethod == "Pendente" || appt.paymentMethod.isEmpty())) {
                    repository.updateAppointmentPaymentMethod(id, "Pix")
                }
            }
        }
    }

    // Quick Action: Update Payment Method
    fun updateAppointmentPayment(id: Int, paymentMethod: String) {
        viewModelScope.launch {
            repository.updateAppointmentPaymentMethod(id, paymentMethod)
        }
    }

    // Delete appointment
    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    // Delete client
    fun deleteClient(client: Client) {
        viewModelScope.launch {
            repository.deleteClient(client)
        }
    }

    // Save settings in SharedPreferences
    fun saveSettings(template: String, shopName: String, integrationEnabled: Boolean) {
        sharedPrefs.edit().apply {
            putString("whatsapp_template", template)
            putString("barber_name", shopName)
            putBoolean("whatsapp_integration", integrationEnabled)
            apply()
        }
        _whatsappTemplate.value = template
        _barberName.value = shopName
        _whatsappIntegration.value = integrationEnabled
    }

    // Import device contacts mapping to barber clients
    fun importDeviceContacts(onComplete: (importedCount: Int) -> Unit) {
        viewModelScope.launch {
            var imported = 0
            try {
                val context = getApplication<Application>()
                val cursor = context.contentResolver.query(
                    android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null,
                    null,
                    null
                )
                
                cursor?.use {
                    val nameIdx = it.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numIdx = it.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER)
                    
                    while (it.moveToNext()) {
                        val name = if (nameIdx >= 0) it.getString(nameIdx) else ""
                        val rawNumber = if (numIdx >= 0) it.getString(numIdx) else ""
                        if (name.isNotEmpty() && rawNumber.isNotEmpty()) {
                            val cleanNumber = rawNumber.replace(Regex("[^0-9]"), "")
                            val finalPhone = if (cleanNumber.startsWith("55") && cleanNumber.length >= 12) {
                                cleanNumber.substring(2)
                            } else cleanNumber
                            
                            if (finalPhone.length >= 8) {
                                val existing = repository.getClientByPhone(finalPhone)
                                if (existing == null) {
                                    val newClient = Client(name = name, phone = finalPhone, notes = "Importado da agenda")
                                    repository.insertClient(newClient)
                                    imported++
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            onComplete(imported)
        }
    }

    // Generate custom WhatsApp message intent URL for Barber reminder
    fun getWhatsAppReminderUrl(appointment: Appointment): String {
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date(appointment.dateTimeMillis))
        val timeStr = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date(appointment.dateTimeMillis))
        val priceStr = String.format(Locale("pt", "BR"), "%.2f", appointment.price)
        
        // Custom text parsing using new dynamic template configurations
        val templateText = _whatsappTemplate.value
        val text = templateText
            .replace("{cliente}", appointment.clientName)
            .replace("{data}", dateStr)
            .replace("{hora}", timeStr)
            .replace("{servico}", appointment.serviceType)
            .replace("{preco}", priceStr)
            .replace("{barbearia}", _barberName.value)
        
        val encodedText = java.net.URLEncoder.encode(text, "UTF-8")
        val cleanPhone = appointment.clientPhone.replace(Regex("[^0-9]"), "")
        // Format with brazillian country code prefix 55 if not present
        val phoneWithCountry = if (cleanPhone.length == 11 || cleanPhone.length == 10) "55$cleanPhone" else cleanPhone
        
        return "https://api.whatsapp.com/send?phone=$phoneWithCountry&text=$encodedText"
    }

    // Financial Analysis calculations
    fun getFinancialReportForMonth(monthIndex: Int, year: Int): FinancialReport {
        val appointments = allAppointments.value
        val calendar = Calendar.getInstance()

        val filtered = appointments.filter { appt ->
            calendar.timeInMillis = appt.dateTimeMillis
            calendar.get(Calendar.MONTH) == monthIndex && calendar.get(Calendar.YEAR) == year
        }

        val completedServices = filtered.filter { it.status == "Completed" }
        val scheduledServices = filtered.filter { it.status == "Scheduled" }
        val canceledServices = filtered.filter { it.status == "Canceled" }

        val totalEarnings = completedServices.sumOf { it.price }
        val projectedEarnings = scheduledServices.sumOf { it.price }

        // Earnings by payment method
        val pixEarnings = completedServices.filter { it.paymentMethod.equals("Pix", ignoreCase = true) }.sumOf { it.price }
        val creditEarnings = completedServices.filter { it.paymentMethod.contains("Crédito", ignoreCase = true) }.sumOf { it.price }
        val debitEarnings = completedServices.filter { it.paymentMethod.contains("Débito", ignoreCase = true) }.sumOf { it.price }
        val cashEarnings = completedServices.filter { it.paymentMethod.contains("Dinheiro", ignoreCase = true) }.sumOf { it.price }

        // Most popular services
        val serviceCounts = completedServices.groupBy { it.serviceType }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }

        val topService = serviceCounts.firstOrNull()?.first ?: "Nenhum"

        return FinancialReport(
            monthName = getMonthNameBrazilian(monthIndex),
            year = year,
            totalEarnings = totalEarnings,
            projectedEarnings = projectedEarnings,
            completedCount = completedServices.size,
            scheduledCount = scheduledServices.size,
            canceledCount = canceledServices.size,
            pixEarnings = pixEarnings,
            creditEarnings = creditEarnings,
            debitEarnings = debitEarnings,
            cashEarnings = cashEarnings,
            topService = topService,
            monthlyAppointments = filtered
        )
    }

    private fun getMonthNameBrazilian(monthIndex: Int): String {
        return when (monthIndex) {
            0 -> "Janeiro"
            1 -> "Fevereiro"
            2 -> "Março"
            3 -> "Abril"
            4 -> "Maio"
            5 -> "Junho"
            6 -> "Julho"
            7 -> "Agosto"
            8 -> "Setembro"
            9 -> "Outubro"
            10 -> "Novembro"
            11 -> "Dezembro"
            else -> ""
        }
    }

    // Database Seeding
    private suspend fun seedInitialData() {
        // Sample Clients
        val c1 = Client(name = "Bruno Henrique", phone = "11988888888", notes = "Corte degradê de 15 em 15 dias")
        val c2 = Client(name = "Marcelo Silva", phone = "11977777777", notes = "Gosta de café forte, aparar barba com toalha quente")
        val c3 = Client(name = "Rodrigo Oliveira", phone = "11966666666", notes = "Cabelo clássico com tesoura e pigmentação")
        val c4 = Client(name = "Gabriel Mendes", phone = "11955555555", notes = "Corte infantil do pequeno Lucas também")

        val id1 = repository.insertClient(c1).toInt()
        val id2 = repository.insertClient(c2).toInt()
        val id3 = repository.insertClient(c3).toInt()
        val id4 = repository.insertClient(c4).toInt()

        // Helper to get mills
        val today = Calendar.getInstance()

        // Create appointments for "Today"
        val today1 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
        }
        val today2 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 14)
            set(Calendar.MINUTE, 30)
        }
        val today3 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 16)
            set(Calendar.MINUTE, 0)
        }

        // Create appointments for "Tomorrow"
        val tomorrow1 = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
        }
        val tomorrow2 = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 15)
            set(Calendar.MINUTE, 15)
        }

        // Past completed services (last week) for finance report representation
        val lastWeek1 = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -2)
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 0)
        }
        val lastWeek2 = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -5)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 30)
        }

        repository.insertAppointment(
            Appointment(
                clientId = id1,
                clientName = "Bruno Henrique",
                clientPhone = "11988888888",
                dateTimeMillis = today1.timeInMillis,
                serviceType = "Degradê + Barba",
                price = 75.00,
                status = "Scheduled",
                paymentMethod = "Pendente",
                notes = "Usar pomada matte no cabelo"
            )
        )

        repository.insertAppointment(
            Appointment(
                clientId = id2,
                clientName = "Marcelo Silva",
                clientPhone = "11977777777",
                dateTimeMillis = today2.timeInMillis,
                serviceType = "Barba Clássica (Toalha)",
                price = 35.00,
                status = "Completed",
                paymentMethod = "Pix",
                notes = "Excelente atendimento"
            )
        )

        repository.insertAppointment(
            Appointment(
                clientId = id3,
                clientName = "Rodrigo Oliveira",
                clientPhone = "11966666666",
                dateTimeMillis = today3.timeInMillis,
                serviceType = "Corte na Tesoura",
                price = 50.00,
                status = "Scheduled",
                paymentMethod = "Pendente"
            )
        )

        repository.insertAppointment(
            Appointment(
                clientId = id4,
                clientName = "Gabriel Mendes",
                clientPhone = "11955555555",
                dateTimeMillis = tomorrow1.timeInMillis,
                serviceType = "Corte + Hidratação",
                price = 80.00,
                status = "Scheduled",
                paymentMethod = "Pendente"
            )
        )

        repository.insertAppointment(
            Appointment(
                clientId = id1,
                clientName = "Bruno Henrique",
                clientPhone = "11988888888",
                dateTimeMillis = tomorrow2.timeInMillis,
                serviceType = "Aparar Sobrancelha",
                price = 15.00,
                status = "Scheduled",
                paymentMethod = "Pendente"
            )
        )

        repository.insertAppointment(
            Appointment(
                clientId = id2,
                clientName = "Marcelo Silva",
                clientPhone = "11977777777",
                dateTimeMillis = lastWeek1.timeInMillis,
                serviceType = "Corte Máquina",
                price = 40.00,
                status = "Completed",
                paymentMethod = "Dinheiro"
            )
        )

        repository.insertAppointment(
            Appointment(
                clientId = id3,
                clientName = "Rodrigo Oliveira",
                clientPhone = "11966666666",
                dateTimeMillis = lastWeek2.timeInMillis,
                serviceType = "Selagem Térmica",
                price = 110.00,
                status = "Completed",
                paymentMethod = "Cartão de Crédito"
            )
        )
    }
}

data class FinancialReport(
    val monthName: String,
    val year: Int,
    val totalEarnings: Double,
    val projectedEarnings: Double,
    val completedCount: Int,
    val scheduledCount: Int,
    val canceledCount: Int,
    val pixEarnings: Double,
    val creditEarnings: Double,
    val debitEarnings: Double,
    val cashEarnings: Double,
    val topService: String,
    val monthlyAppointments: List<Appointment>
)
