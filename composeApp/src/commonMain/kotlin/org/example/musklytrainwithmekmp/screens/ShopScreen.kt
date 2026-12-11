package org.example.musklytrainwithmekmp.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import muskly_trainwithme_kmp.composeapp.generated.resources.Res
import muskly_trainwithme_kmp.composeapp.generated.resources.chiguicoin_png
import muskly_trainwithme_kmp.composeapp.generated.resources.default_shop_png
import muskly_trainwithme_kmp.composeapp.generated.resources.img17
import muskly_trainwithme_kmp.composeapp.generated.resources.img18
import muskly_trainwithme_kmp.composeapp.generated.resources.img19
import org.example.musklytrainwithmekmp.Item
import org.example.musklytrainwithmekmp.ShopViewModel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun Shop_Screen(viewModel: ShopViewModel) {
    val coins by viewModel.coins.collectAsState()
    val characterName by viewModel.characterName.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val shopItems by viewModel.shopItems.collectAsState()
    val inventoryItems by viewModel.inventoryItems.collectAsState()
    val itemToBuy by viewModel.itemToBuy.collectAsState()
    val purchaseMessage by viewModel.purchaseMessage.collectAsState()
    val sunglassesEquipped by viewModel.isSunglassesEquipped.collectAsState()
    val capEquipped by viewModel.isCapEquipped.collectAsState()
    val tshirtEquipped by viewModel.isTshirtEquipped.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(Res.drawable.chiguicoin_png), "Coins", Modifier.size(34.dp))
            Text(
                text = coins.toString(),
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        Text(
            text = characterName,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
        )

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                painterResource(Res.drawable.default_shop_png),
                contentDescription = "Your character",
                modifier = Modifier.size(128.dp),
            )
            if (sunglassesEquipped) ShopAccessory(Res.drawable.img17, (-20).dp)
            if (capEquipped) ShopAccessory(Res.drawable.img18, (-48).dp)
            if (tshirtEquipped) ShopAccessory(Res.drawable.img19, 30.dp)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Inventory", "Shop").forEach { tab ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.selectTab(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = tab,
                        fontSize = 20.sp,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == tab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    if (selectedTab == tab) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.55f)
                                .height(3.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50)),
                        )
                    }
                }
            }
        }

        val displayedItems = if (selectedTab == "Shop") shopItems else inventoryItems
        if (displayedItems.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(if (selectedTab == "Shop") "You bought everything!" else "Your inventory is empty.")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(displayedItems, key = { it.id }) { item ->
                    ShopItemCard(
                        item = item,
                        inventory = selectedTab == "Inventory",
                        onClick = {
                            if (selectedTab == "Shop") viewModel.showBuyDialog(item)
                            else viewModel.toggleEquip(item)
                        },
                    )
                }
            }
        }
    }

    itemToBuy?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDialog,
            title = { Text("Confirm purchase") },
            text = { Text("Buy ${item.name} for ${item.price} coins?") },
            confirmButton = { Button(onClick = { viewModel.confirmPurchase(item) }) { Text("Buy") } },
            dismissButton = { OutlinedButton(onClick = viewModel::dismissDialog) { Text("Cancel") } },
        )
    }

    purchaseMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissPurchaseMessage,
            title = { Text("Shop") },
            text = { Text(message) },
            confirmButton = { Button(onClick = viewModel::dismissPurchaseMessage) { Text("OK") } },
        )
    }
}

@Composable
private fun ShopAccessory(resource: DrawableResource, yOffset: Dp) {
    Image(
        painter = painterResource(resource),
        contentDescription = "Equipped accessory",
        modifier = Modifier.size(72.dp).offset(y = yOffset),
    )
}

@Composable
private fun ShopItemCard(item: Item, inventory: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val icon = when (item.name.lowercase()) {
            "t-shirt", "tshirt", "shirt" -> Icons.Default.Checkroom
            "cap", "hat" -> Icons.Default.Headphones
            "sunglasses", "glasses" -> Icons.Default.Visibility
            "watch" -> Icons.Default.Schedule
            else -> Icons.Default.Favorite
        }
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = item.name,
            modifier = Modifier.size(34.dp),
            tint = MaterialTheme.colorScheme.onSecondary,
        )
        Text(item.name, fontWeight = FontWeight.Bold)
        if (!inventory) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.price.toString(), color = MaterialTheme.colorScheme.onSecondary)
                Image(painterResource(Res.drawable.chiguicoin_png), "Coins", Modifier.size(18.dp))
            }
        }
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (inventory && item.isEquipped) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            ),
        ) {
            Text(when {
                !inventory -> "Buy"
                item.isEquipped -> "Unequip"
                else -> "Equip"
            })
        }
    }
}
