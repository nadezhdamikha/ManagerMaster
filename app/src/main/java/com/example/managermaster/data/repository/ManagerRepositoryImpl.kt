package com.example.managermaster.data.repository

import android.content.Context
import com.example.managermaster.data.database.AppDatabase
import com.example.managermaster.data.entity.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlinx.coroutines.flow.first


class ManagerRepositoryImpl(
    context: Context,
    private val backgroundDispatcher: CoroutineDispatcher
) : ManagerRepository {
    private val database = AppDatabase.getInstance(context)
    private val cardsDao = database.cardDao()
    private val clientsDao = database.clientsDao()
    private val serviceDao = database.serviceDao()

    // CLIENTS
    override fun getAllClients(): Flow<List<Clients>> = clientsDao.getAllClients()

    override suspend fun insertClient(client: Clients): Long {
        return withContext(backgroundDispatcher) {
            clientsDao.insert(client)
        }
    }

    override suspend fun updateClient(client: Clients) : Int {
        return withContext(backgroundDispatcher) {
            clientsDao.updateClients(client)
        }
    }

    override suspend fun deleteClient(client: Clients) : Int {
        return withContext(backgroundDispatcher) {
            clientsDao.deleteClients(client)
        }
    }

    // SERVICES
    override fun getAllServices(): Flow<List<Service>> = serviceDao.getAllServices()

    override suspend fun insertService(service: Service) : Long  {
        return withContext(backgroundDispatcher) {
            serviceDao.insert(service)
        }
    }

    override suspend fun updateService(service: Service) : Int {
        return withContext(backgroundDispatcher) {
            serviceDao.updateServices(service)
        }
    }

    override suspend fun deleteService(service: Service) : Int {
        return withContext(backgroundDispatcher) {
            serviceDao.deleteServices(service)
        }
    }

    // CARDS
    override fun getAllCards(): Flow<List<Cards>> = cardsDao.getAllCards()

    override suspend fun insertCard(card: Cards) : Long{
        return withContext(backgroundDispatcher) {
            cardsDao.insert(card)
        }
    }

    override suspend fun updateCard(card: Cards) : Int {
        return withContext(backgroundDispatcher) {
            cardsDao.updateCards(card)
        }
    }

    override suspend fun deleteCard(card: Cards) : Int {
        return withContext(backgroundDispatcher) {
            cardsDao.deleteCards(card)
        }
    }

    override suspend fun getCardById(cardId: Int): Cards {
        return cardsDao.getCardById(cardId)
    }

    // DETAILS
    override fun getCardsWithDetails(): Flow<List<CardWithDetails>> {
        return cardsDao.getCardsWithDetails()
    }

    override suspend fun getTimeSlotsForDay(date: Long): List<TimeSlot> {
        // Переключаемся на фоновый поток для работы с БД
        return withContext(backgroundDispatcher) {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = date
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val startOfDay = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val endOfDay = calendar.timeInMillis

            // Добавляем .first(), чтобы получить текущий список из Flow
            val cards = cardsDao.getCardsForDay(startOfDay, endOfDay).first()

            val slots = mutableListOf<TimeSlot>()
            val workStart = 9
            val workEnd = 20
            val slotDuration = 15

            val slotCalendar = Calendar.getInstance().apply {
                timeInMillis = startOfDay
                set(Calendar.HOUR_OF_DAY, workStart)
                set(Calendar.MINUTE, 0)
            }

            while (slotCalendar.get(Calendar.HOUR_OF_DAY) < workEnd) {
                val slotStart = slotCalendar.timeInMillis
                val slotEnd = slotStart + slotDuration * 60 * 1000

                // Теперь cards — это снова List, и .any будет работать
                val isBusy = cards.any { card ->
                    val service = serviceDao.getServiceById(card.serviceId)
                    if (service == null) return@any false

                    val existingStart = card.dateTime
                    val existingEnd = existingStart + service.duration * 60 * 1000

                    existingStart < slotEnd && existingEnd > slotStart
                }

                slots.add(
                    TimeSlot(
                        startTime = slotStart,
                        endTime = slotEnd,
                        isBusy = isBusy
                    )
                )
                slotCalendar.add(Calendar.MINUTE, slotDuration)
            }
            slots // Возвращаем результат
        }
    }

}
