package com.example.ui.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.pet.ItemCategory
import com.example.pet.PetShopManager
import com.example.pet.PetWalletManager
import com.example.pet.ShopItem
import com.example.ui.common.FastModalDialog
import kotlin.math.roundToInt

@Composable
fun PetShopDialog(
    shopManager: PetShopManager,
    walletManager: PetWalletManager,
    onDismiss: () -> Unit
) {
    val tokens by walletManager.tokens.collectAsStateWithLifecycle()
    val ownedIds by shopManager.ownedItemIds.collectAsStateWithLifecycle()
    val equippedAccessory by shopManager.equippedAccessory.collectAsStateWithLifecycle()
    val equippedHeadwear by shopManager.equippedHeadwear.collectAsStateWithLifecycle()
    val equippedPose by shopManager.equippedPose.collectAsStateWithLifecycle()
    val equippedPet by shopManager.equippedPet.collectAsStateWithLifecycle()
    val equippedPets by shopManager.equippedPets.collectAsStateWithLifecycle()
    val equippedFur by shopManager.equippedFur.collectAsStateWithLifecycle()
    val equippedLegendary by shopManager.equippedLegendary.collectAsStateWithLifecycle()
    val equippedWidgetBg by shopManager.equippedWidgetBg.collectAsStateWithLifecycle()
    val equippedWidgetBorder by shopManager.equippedWidgetBorder.collectAsStateWithLifecycle()
    val widgetBorderThickness by shopManager.widgetBorderThickness.collectAsStateWithLifecycle()
    val equippedClickEffect by shopManager.equippedClickEffect.collectAsStateWithLifecycle()

    var selectedCategoryIndex by remember { mutableStateOf(0) }
    var previewItem by remember { mutableStateOf<ShopItem?>(null) }
    val categories = remember { ItemCategory.entries }
    val currentCategory = categories.getOrElse(selectedCategoryIndex) { categories.first() }

    val filteredItems = remember(selectedCategoryIndex) {
        val targetCategory = categories.getOrElse(selectedCategoryIndex) { categories.first() }
        shopManager.allItems.filter { it.category == targetCategory }
    }

    val itemsListContent: @Composable (Modifier) -> Unit = { listModifier ->
        LazyColumn(
            modifier = listModifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredItems, key = { it.id }) { item ->
                val isOwned = item.id == "wbg_black" || item.id == "wborder_default" || ownedIds.contains(item.id)
                val isEquipped = when (item.category) {
                    ItemCategory.ACCESSORY -> equippedAccessory == item.id
                    ItemCategory.HEADWEAR -> equippedHeadwear == item.id
                    ItemCategory.PET -> equippedPets.contains(item.id)
                    ItemCategory.POSE -> equippedPose == item.id
                    ItemCategory.OUTFIT -> equippedAccessory == item.id
                    ItemCategory.FUR -> equippedFur == item.id
                    ItemCategory.LEGENDARY -> equippedLegendary == item.id
                    ItemCategory.WIDGET_BG -> equippedWidgetBg == item.id
                    ItemCategory.WIDGET_BORDER -> equippedWidgetBorder == item.id
                    ItemCategory.CLICK_EFFECT -> equippedClickEffect == item.id
                }
                val isSelectedForPreview = previewItem?.id == item.id

                ShopItemRow(
                    item = item,
                    equippedPose = equippedPose,
                    equippedHeadwear = equippedHeadwear,
                    equippedAccessory = equippedAccessory,
                    equippedFur = equippedFur,
                    equippedLegendary = equippedLegendary,
                    equippedWidgetBg = equippedWidgetBg,
                    widgetBorderThickness = widgetBorderThickness,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    isSelectedForPreview = isSelectedForPreview,
                    canAfford = tokens >= item.price,
                    onSelectPreview = {
                        previewItem = if (previewItem?.id == item.id) null else item
                    },
                    onBuy = {
                        if (shopManager.buyItem(item, walletManager)) {
                            previewItem = item
                        }
                    },
                    onEquipToggle = {
                        shopManager.equipItem(item)
                        previewItem = item
                    }
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscapeCompact = (maxWidth > maxHeight) && (maxHeight < 500.dp)

        if (isLandscapeCompact) {
            FastModalDialog(
                onDismissRequest = onDismiss,
                title = null,
                text = {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val contentHeight = if (constraints.hasBoundedHeight) {
                            maxHeight.coerceAtLeast(210.dp)
                        } else {
                            290.dp
                        }
                        val stageSize = if (contentHeight < 250.dp) 96.dp else 112.dp

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(contentHeight)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.shop_title),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.shop_coins_format, tokens),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("shop_close_button")
                                ) {
                                    Text(
                                        stringResource(R.string.action_close),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(184.dp)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FoxStagePreview(
                                        equippedHeadwear = equippedHeadwear,
                                        equippedAccessory = equippedAccessory,
                                        equippedPose = equippedPose,
                                        equippedFur = equippedFur,
                                        equippedLegendary = equippedLegendary,
                                        equippedPet = equippedPet,
                                        equippedPets = equippedPets,
                                        equippedClickEffect = equippedClickEffect,
                                        equippedWidgetBg = equippedWidgetBg,
                                        equippedWidgetBorder = equippedWidgetBorder,
                                        widgetBorderThickness = widgetBorderThickness,
                                        previewItem = previewItem,
                                        currentCategory = currentCategory,
                                        stageSize = stageSize,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("shop_category_row"),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        contentPadding = PaddingValues(horizontal = 2.dp)
                                    ) {
                                        itemsIndexed(categories) { index, category ->
                                            val isSelected = selectedCategoryIndex == index
                                            Box(
                                                modifier = Modifier
                                                    .testTag("shop_category_${category.name}")
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        if (isSelected) {
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                        }
                                                    )
                                                    .border(
                                                        width = if (isSelected) 1.dp else 0.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable { selectedCategoryIndex = index }
                                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stringResource(category.titleRes),
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (currentCategory == ItemCategory.WIDGET_BORDER) {
                                        BorderThicknessBar(
                                            thickness = widgetBorderThickness,
                                            compact = true,
                                            onThicknessChange = {
                                                shopManager.setWidgetBorderThickness(it, sync = false)
                                            },
                                            onThicknessChangeFinished = {
                                                shopManager.syncWidget()
                                            }
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }

                                    itemsListContent(
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = null
            )
        } else {
            FastModalDialog(
                onDismissRequest = onDismiss,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.shop_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.shop_coins_format, tokens),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                },
                text = {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val boundedMaxHeight = if (constraints.hasBoundedHeight) maxHeight else 460.dp
                        val sliderReserve = if (currentCategory == ItemCategory.WIDGET_BORDER) 64.dp else 0.dp
                        val listHeight = minOf(290.dp - sliderReserve, (boundedMaxHeight - 180.dp - sliderReserve).coerceAtLeast(120.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            FoxStagePreview(
                                equippedHeadwear = equippedHeadwear,
                                equippedAccessory = equippedAccessory,
                                equippedPose = equippedPose,
                                equippedFur = equippedFur,
                                equippedLegendary = equippedLegendary,
                                equippedPet = equippedPet,
                                equippedPets = equippedPets,
                                equippedClickEffect = equippedClickEffect,
                                equippedWidgetBg = equippedWidgetBg,
                                equippedWidgetBorder = equippedWidgetBorder,
                                widgetBorderThickness = widgetBorderThickness,
                                previewItem = previewItem,
                                currentCategory = currentCategory,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ScrollableTabRow(
                                selectedTabIndex = selectedCategoryIndex,
                                edgePadding = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                categories.forEachIndexed { index, category ->
                                    Tab(
                                        modifier = Modifier.testTag("shop_category_${category.name}"),
                                        selected = selectedCategoryIndex == index,
                                        onClick = {
                                            selectedCategoryIndex = index
                                        },
                                        text = { Text(stringResource(category.titleRes), fontSize = 13.sp) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (currentCategory == ItemCategory.WIDGET_BORDER) {
                                BorderThicknessBar(
                                    thickness = widgetBorderThickness,
                                    compact = false,
                                    onThicknessChange = {
                                        shopManager.setWidgetBorderThickness(it, sync = false)
                                    },
                                    onThicknessChangeFinished = {
                                        shopManager.syncWidget()
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            itemsListContent(
                                Modifier
                                    .fillMaxWidth()
                                    .height(listHeight)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("shop_close_button")
                    ) {
                        Text(stringResource(R.string.action_close), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            )
        }
    }
}

@Composable
private fun BorderThicknessBar(
    thickness: Int,
    compact: Boolean,
    onThicknessChange: (Int) -> Unit,
    onThicknessChangeFinished: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(
                horizontal = 12.dp,
                vertical = if (compact) 6.dp else 8.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.shop_border_thickness),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (thickness <= 0) stringResource(R.string.shop_border_none) else "$thickness",
                modifier = Modifier.testTag("widget_border_thickness_value"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = thickness.toFloat(),
            onValueChange = { onThicknessChange(it.roundToInt()) },
            onValueChangeFinished = onThicknessChangeFinished,
            valueRange = PetShopManager.MIN_WIDGET_BORDER_THICKNESS.toFloat()..PetShopManager.MAX_WIDGET_BORDER_THICKNESS.toFloat(),
            steps = (PetShopManager.MAX_WIDGET_BORDER_THICKNESS - PetShopManager.MIN_WIDGET_BORDER_THICKNESS) - 1,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 28.dp else 32.dp)
                .testTag("widget_border_thickness_slider")
        )
    }
}

@Composable
private fun ShopItemRow(
    item: ShopItem,
    equippedPose: String?,
    equippedHeadwear: String?,
    equippedAccessory: String?,
    equippedFur: String,
    equippedLegendary: String?,
    equippedWidgetBg: String,
    widgetBorderThickness: Int,
    isOwned: Boolean,
    isEquipped: Boolean,
    isSelectedForPreview: Boolean,
    canAfford: Boolean,
    onSelectPreview: () -> Unit,
    onBuy: () -> Unit,
    onEquipToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isSelectedForPreview) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = if (isSelectedForPreview) 1.5.dp else 1.dp,
                color = if (isSelectedForPreview) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onSelectPreview)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            FoxPixelPreview(
                item = item,
                equippedPose = equippedPose,
                equippedHeadwear = equippedHeadwear,
                equippedAccessory = equippedAccessory,
                equippedFur = equippedFur,
                equippedLegendary = equippedLegendary,
                equippedWidgetBg = equippedWidgetBg,
                widgetBorderThickness = widgetBorderThickness,
                modifier = Modifier.testTag("item_preview_${item.id}")
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                val localizedItemName = PetShopManager.getItemNameRes(item.id)
                    .let { if (it != 0) stringResource(it) else item.name }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = localizedItemName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isSelectedForPreview) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.status_trying_on),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isOwned) {
                        stringResource(if (isEquipped) R.string.action_equipped else R.string.status_owned)
                    } else {
                        stringResource(R.string.shop_coins_format, item.price)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isOwned) {
                        if (isEquipped) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                    } else {
                        Color(0xFFF97316)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isOwned) {
            if (isEquipped) {
                Button(
                    onClick = onEquipToggle,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(stringResource(R.string.action_equipped), fontSize = 11.sp)
                }
            } else {
                OutlinedButton(
                    onClick = onEquipToggle,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(stringResource(R.string.action_equip), fontSize = 11.sp)
                }
            }
        } else {
            Button(
                onClick = onBuy,
                enabled = canAfford,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(stringResource(R.string.action_buy), fontSize = 11.sp)
            }
        }
    }
}
