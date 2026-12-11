package org.example.musklytrainwithmekmp

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class Item(
    val id: String = Random.nextInt().toString(),
    val name: String,
    val price: Int,
    val icon: String,
    val isEquipped: Boolean = false
)

class ShopViewModel(repository: UserDataRepository? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _coins = MutableStateFlow(500)
    val coins: StateFlow<Int> = _coins.asStateFlow()

    private val _characterName = MutableStateFlow(
        repository?.userData?.value?.perfil?.nombreMascota?.trim()?.ifBlank { "Musk" } ?: "Musk",
    )
    val characterName: StateFlow<String> = _characterName.asStateFlow()

    fun setCharacterName(name: String) {
        _characterName.value = name.trim().ifBlank { "Musk" }
    }

    private val _selectedTab = MutableStateFlow("Shop")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _shopItems = MutableStateFlow(
        listOf(
            Item(name = "Sunglasses", price = 80, icon = "visibility"),
            Item(name = "Watch", price = 120, icon = "watch")
        )
    )
    val shopItems = _shopItems.asStateFlow()

    private val _inventoryItems = MutableStateFlow(
        listOf(
            Item(name = "T-shirt", price = 0, icon = "checkroom"),
            Item(name = "Cap", price = 0, icon = "face"),
        )
    )
    val inventoryItems = _inventoryItems.asStateFlow()

    private val _itemToBuy = MutableStateFlow<Item?>(null)
    val itemToBuy: StateFlow<Item?> = _itemToBuy.asStateFlow()

    private val _purchaseMessage = MutableStateFlow<String?>(null)
    val purchaseMessage: StateFlow<String?> = _purchaseMessage.asStateFlow()

    // Estado de accesorios equipados
    private val _isSunglassesEquipped = MutableStateFlow(false)
    val isSunglassesEquipped = _isSunglassesEquipped.asStateFlow()

    private val _isCapEquipped = MutableStateFlow(false)
    val isCapEquipped = _isCapEquipped.asStateFlow()

    private val _isTshirtEquipped = MutableStateFlow(false)
    val isTshirtEquipped = _isTshirtEquipped.asStateFlow()

    init {
        repository?.let { store ->
            scope.launch {
                store.userData.collect { data ->
                    _characterName.value = data?.perfil?.nombreMascota?.trim().orEmpty().ifBlank { "Musk" }
                }
            }
        }
    }

    // -------------------- FUNCIONES ---------------------
    fun selectTab(tab: String) {
        _selectedTab.value = tab
    }

    fun showBuyDialog(item: Item) {
        _purchaseMessage.value = null
        _itemToBuy.value = item
    }

    fun dismissDialog() {
        _itemToBuy.value = null
    }

    fun dismissPurchaseMessage() {
        _purchaseMessage.value = null
    }

    fun confirmPurchase(item: Item) {
        val availableItem = _shopItems.value.firstOrNull { it.id == item.id }
        when {
            availableItem == null -> _purchaseMessage.value = "This item is no longer available."
            _coins.value < availableItem.price -> _purchaseMessage.value = "You don't have enough coins."
            else -> {
                _coins.value -= availableItem.price
                _shopItems.update { items -> items.filterNot { it.id == availableItem.id } }
                _inventoryItems.update { items -> items + availableItem.copy(isEquipped = false) }
            }
        }
        _itemToBuy.value = null
    }

    fun toggleEquip(item: Item) {
        val updatedInventory = _inventoryItems.value.map { current ->
            if (current.id == item.id) current.copy(isEquipped = !current.isEquipped) else current
        }
        _inventoryItems.value = updatedInventory
        updatedInventory.forEach(::applyEquipment)
    }

    private fun applyEquipment(item: Item) {
        when(item.name){
            "Sunglasses" -> _isSunglassesEquipped.value = item.isEquipped
            "Cap"        -> _isCapEquipped.value = item.isEquipped
            "T-shirt"    -> _isTshirtEquipped.value = item.isEquipped
        }
    }

    fun addCoins(amount: Int) { _coins.value += amount }
}
