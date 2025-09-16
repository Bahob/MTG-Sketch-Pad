package com.alpha.mtgsketchpad.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alpha.mtgsketchpad.database.AppDatabase
import com.alpha.mtgsketchpad.model.Cards
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CardViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).cardDao()


    private val _cards = MutableStateFlow<List<Cards>>(emptyList())
    val cards: StateFlow<List<Cards>> = _cards

    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories

    // --- Search & Filter ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    // Combined filtered list
    val filteredCards: StateFlow<List<Cards>> = combine(
        _cards, _searchQuery, _selectedCategory
    ) { allCards, query, category ->
        allCards.filter { card ->
            val matchesQuery = card.name.contains(query, ignoreCase = true)
            val matchesCategory = category == null || card.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, started = kotlinx.coroutines.flow.SharingStarted.Lazily, initialValue = emptyList())


    init {
        loadCards()
    }

    private fun loadCards() {
        viewModelScope.launch {
            _cards.value = dao.getAllCards()
            _categories.value = _cards.value.map { it.category }.distinct()
        }
    }

    fun saveCard(card: Cards) {
        val entity = Cards(
            name = card.name,
            castingCost = card.castingCost,
            cardType = card.cardType,
            category = card.category,
            rules = card.rules,
            additonalRules = card.additonalRules,
            power = card.power,
            toughness = card.toughness
        )
        viewModelScope.launch {
            dao.insertCard(entity)
            loadCards()
            Toast.makeText(getApplication(), "Card saved", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteCard(cardEntity: Cards) {
        viewModelScope.launch {
            dao.deleteCard(cardEntity)
            loadCards()
            Toast.makeText(getApplication(), "Card deleted", Toast.LENGTH_SHORT).show()
        }
    }

    fun updateCard(updatedCard: Cards) {
        println("Updating card: $updatedCard")
        viewModelScope.launch {
            dao.updateCard(updatedCard)
            loadCards()
            Toast.makeText(getApplication(), "Card updated", Toast.LENGTH_SHORT).show()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String?) {
        _selectedCategory.value = category
    }

}
