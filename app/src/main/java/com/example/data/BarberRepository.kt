package com.example.data

import kotlinx.coroutines.flow.Flow

class BarberRepository(private val barberDao: BarberDao) {

    // Clients
    val allClients: Flow<List<Client>> = barberDao.getAllClients()

    suspend fun getClientById(id: Int): Client? = barberDao.getClientById(id)

    suspend fun getClientByPhone(phone: String): Client? = barberDao.getClientByPhone(phone)

    suspend fun insertClient(client: Client): Long = barberDao.insertClient(client)

    suspend fun deleteClient(client: Client) = barberDao.deleteClient(client)


    // Appointments / Schedules
    val allAppointments: Flow<List<Appointment>> = barberDao.getAllAppointments()

    fun getAppointmentsInTimeRange(startMillis: Long, endMillis: Long): Flow<List<Appointment>> {
        return barberDao.getAppointmentsInTimeRange(startMillis, endMillis)
    }

    suspend fun getAppointmentById(id: Int): Appointment? = barberDao.getAppointmentById(id)

    suspend fun insertAppointment(appointment: Appointment): Long = barberDao.insertAppointment(appointment)

    suspend fun updateAppointment(appointment: Appointment) = barberDao.updateAppointment(appointment)

    suspend fun deleteAppointment(appointment: Appointment) = barberDao.deleteAppointment(appointment)

    suspend fun updateAppointmentStatus(id: Int, status: String) = barberDao.updateAppointmentStatus(id, status)

    suspend fun updateAppointmentPaymentMethod(id: Int, payload: String) = barberDao.updateAppointmentPaymentMethod(id, payload)
}
