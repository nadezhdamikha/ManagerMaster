package com.example.managermaster.data

import androidx.lifecycle.*
import com.example.managermaster.data.entity.*
import com.example.managermaster.data.repository.ManagerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DatabaseViewModel(private val repository: ManagerRepository) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    val clients: LiveData<List<Clients>> = repository.getAllClients().asLiveData()
    val services: LiveData<List<Service>> = repository.getAllServices().asLiveData()
    val cards: LiveData<List<Cards>> = repository.getAllCards().asLiveData()
    val cardsWithDetails: LiveData<List<CardWithDetails>> = repository.getCardsWithDetails().asLiveData()

    // ================ КЛИЕНТЫ ================
    fun insertClient(fio: String) = launchWithLoading {
        repository.insertClient(Clients(FIO = fio))
    }

    fun updateClient(client: Clients) = launchWithLoading {
        repository.updateClient(client)
    }

    fun deleteClient(client: Clients) = launchWithLoading {
        repository.deleteClient(client)
    }

    // ================ КАРТОЧКИ ================

    // Получение карты по ID
    suspend fun getCardById(id: Int): Cards? {
        return withContext(Dispatchers.IO) {
            repository.getCardById(id)
        }
    }

    fun updateRecordStatus(cardId: Int, newStatus: RecordStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            val card = repository.getCardById(cardId)
            card?.let {
                repository.updateCard(it.copy(status = newStatus))
            }
        }
    }

    fun insertCard(
        clientId: Int,
        serviceId: Int,
        dateTime: Long,
        price: Int,
        payment: RecordPayment,
        place: RecordPlace,
        status: RecordStatus
    ) = launchWithLoading {
        val card = Cards(
            clientId = clientId,
            serviceId = serviceId,
            dateTime = dateTime,
            price = price,
            statusPayment = payment,
            statusPlace = place,
            status = status
        )
        repository.insertCard(card)
    }

    // Полное обновление карты
    fun updateCard(card: Cards) = launchWithLoading {
        repository.updateCard(card)
    }

    // Быстрое обновление оплаты
    fun updateRecordPayment(cardId: Int, newPaymentStatus: RecordPayment) {
        viewModelScope.launch(Dispatchers.IO) {
            val card = repository.getCardById(cardId)
            card?.let {
                repository.updateCard(it.copy(statusPayment = newPaymentStatus))
            }
        }
    }

    // Быстрое обновление места
    fun updateRecordPlace(cardId: Int, newPlaceStatus: RecordPlace) {
        viewModelScope.launch(Dispatchers.IO) {
            val card = repository.getCardById(cardId)
            card?.let {
                repository.updateCard(it.copy(statusPlace = newPlaceStatus))
            }
        }
    }

    private val _notification = MutableLiveData<String?>(null)
    val notification: LiveData<String?> = _notification

    fun deleteCard(card: Cards) = launchWithLoading {
        repository.deleteCard(card)
        _notification.postValue("Запись удалена")
    }

    fun clearNotification() { _notification.value = null }

    // Универсальная обертка для всех suspend функций
    private fun launchWithLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Выполняем саму работу в фоновом потоке
                withContext(Dispatchers.IO) {
                    block()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun insertService(name: String, price: Int, duration: Int, category: String) = launchWithLoading {
        repository.insertService(
            Service(name = name, price = price, duration = duration, category = category)
        )
    }

    fun deleteService(service: Service) = launchWithLoading {
        repository.deleteService(service)
    }

    fun clearErrorMessage() { _errorMessage.value = null }

    suspend fun getTimeSlotsForDay(date: Long): List<TimeSlot> {
        return repository.getTimeSlotsForDay(date)
    }
}
