package com.alpha.mtgsketchpad.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alpha.mtgsketchpad.model.Cards
import com.alpha.mtgsketchpad.sampleCard
import com.alpha.mtgsketchpad.sampleCardLists
import com.alpha.mtgsketchpad.saveBitmapToPng
import com.alpha.mtgsketchpad.ui.theme.MTGSketchPadTheme
import com.alpha.mtgsketchpad.viewmodel.CardViewModel
import dev.shreyaspatil.capturable.capturable
import dev.shreyaspatil.capturable.controller.rememberCaptureController
import kotlinx.coroutines.launch


@Composable
fun MainPagerScreen(modifier: Modifier = Modifier, viewModel: CardViewModel? = null) {
    val tabs = listOf("Create", "Library")
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Tab Row on top
            TabRow(
                selectedTabIndex = pagerState.currentPage
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(title) }
                    )
                }
            }

            // Horizontal Pager for Create + Library
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (tabs[page]) {
                    "Create" -> CreateForm(
                        onCardCreated = { viewModel?.saveCard(it) })

                    "Library" -> LibraryScreen(viewModel = viewModel)
                }
            }
        }

}


@Composable
fun CreateForm(
    onCardCreated: (Cards) -> Unit = {},
    existingCard: Cards? = null,
    onCardUpdated: (Cards) -> Unit = {}
) {
    // Pre-fill if editing
    var name by remember { mutableStateOf(TextFieldValue(existingCard?.name ?: "")) }
    var castingCost by remember { mutableStateOf(TextFieldValue(existingCard?.castingCost ?: "")) }
    var cardType by remember { mutableStateOf(TextFieldValue(existingCard?.cardType ?: "")) }
    var category by remember { mutableStateOf(TextFieldValue(existingCard?.category ?: "")) }
    var rules by remember { mutableStateOf(TextFieldValue(existingCard?.rules ?: "")) }
    var power by remember { mutableStateOf(TextFieldValue(existingCard?.power ?: "")) }
    var toughness by remember { mutableStateOf(TextFieldValue(existingCard?.toughness ?: "")) }
    var additionalRules by remember {
        mutableStateOf(
            if (existingCard != null && existingCard.additonalRules.isNotEmpty())
                existingCard.additonalRules.map { TextFieldValue(it) }
            else listOf(TextFieldValue(""))
        )
    }

    val scrollState = rememberScrollState()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- Form Fields ---
        Row {
            StyledOutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            StyledOutlinedTextField(
                value = castingCost,
                onValueChange = { castingCost = it },
                label = "Casting Cost", modifier = Modifier.weight(1f)
            )
        }

        StyledOutlinedTextField(
            value = cardType,
            onValueChange = { cardType = it },
            label = "Card Type"
        )

        StyledOutlinedTextField(
            value = rules,
            onValueChange = { rules = it },
            label = "Rules",
            modifier = Modifier.height(150.dp)
        )

        // Dynamic additional rules
        Text(
            "Additional Rules",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        additionalRules.forEachIndexed { index, rule ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StyledOutlinedTextField(
                    value = rule,
                    onValueChange = { newValue ->
                        additionalRules =
                            additionalRules.toMutableList().also { it[index] = newValue }
                    },
                    label = "Rule ${index + 1}",
                    modifier = Modifier.weight(1f)
                )
                if (additionalRules.size > 1) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                additionalRules =
                                    additionalRules.toMutableList().also { it.removeAt(index) }
                            }
                            .background(
                                MaterialTheme.colorScheme.primary.copy(.1f),
                            )
                            .padding(8.dp)

                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        TextButton(
            onClick = { additionalRules = additionalRules + TextFieldValue("") },
            shape = RoundedCornerShape(50.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary.copy(.0f),
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("+ Add more")
        }

        Row {
            StyledOutlinedTextField(
                value = power,
                onValueChange = { power = it },
                label = "Power",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            StyledOutlinedTextField(
                value = toughness,
                onValueChange = { toughness = it },
                label = "Toughness",
                modifier = Modifier.weight(1f)
            )
        }

        StyledOutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = "Category"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Preview Card ---

        val cardData = Cards(
            name = name.text,
            castingCost = castingCost.text,
            cardType = cardType.text,
            rules = rules.text,
            additonalRules = additionalRules.map { it.text },
            power = power.text,
            toughness = toughness.text,
            category = category.text
        )

        PreviewCardContent(
            cardData = cardData,
            existingCard = existingCard,
            onCardCreated = onCardCreated,
            onCardUpdated = {
                onCardUpdated.invoke(it.copy(id = existingCard?.id ?: 0))
                println("onUpdatedCard: $it")
            }
        )
    }
}


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PreviewCardContent(
    cardData: Cards = sampleCard,
    existingCard: Cards? = null,
    onCardCreated: (Cards) -> Unit = {},
    onCardUpdated: (Cards) -> Unit = {}
) {

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Preview capture state
    var previewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    val captureController = rememberCaptureController()


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Box(modifier = Modifier.capturable(captureController)) {
                PreviewCard(
                    cardData = cardData
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        // Capture preview card as ImageBitmap
                        coroutineScope.launch {
                            val bitmapAsync = captureController.captureAsync()

                            try {
                                val bitmap = bitmapAsync.await()
                                val uri = saveBitmapToPng(context, bitmap, "card_preview")
                                previewBitmap = bitmap
                                Toast.makeText(context, "Saved PNG: $uri", Toast.LENGTH_SHORT)
                                    .show()

                            } catch (error: Throwable) {
                                // Error occurred, do something.
                            }

                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Export as PNG")
                }
                if (existingCard != null) {
                    Button(onClick = { onCardUpdated(cardData) }) {
                        Text("Update")
                    }
                } else {
                    Button(onClick = { onCardCreated(cardData) }) {
                        Text("Save")
                    }
                }
            }

            previewBitmap?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Preview Exported Image:")
                Image(
                    painter = BitmapPainter(it),
                    contentDescription = "Exported card preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

}

@Composable
fun PreviewCard(cardData: Cards, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = cardData.name,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f)
                )
                Text("{${cardData.castingCost}}",  color = MaterialTheme.colorScheme.onPrimary,)
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimary.copy(.3f),
                modifier = Modifier.padding(vertical = 10.dp)
            )
            Text(cardData.cardType,  color = MaterialTheme.colorScheme.onPrimary,)
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimary.copy(.3f),
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Text(cardData.rules, color = MaterialTheme.colorScheme.onPrimary)
            cardData.additonalRules.forEachIndexed { i, rule ->
                Text(rule, style = TextStyle(), color = MaterialTheme.colorScheme.onPrimary)
            }

            // Text(cardData.category)

            Text(
                "${cardData.power}/${cardData.toughness}",
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.End)
                    .background(
                        MaterialTheme.colorScheme.onPrimary.copy(.1f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(viewModel: CardViewModel? = null) {
    val cards = viewModel?.cards?.collectAsState()?.value ?: sampleCardLists
    val categories = viewModel?.categories?.collectAsState()
    val filteredCards = viewModel?.filteredCards?.collectAsState(initial = cards)
    val searchQuery = viewModel?.searchQuery?.collectAsState() ?: remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    var showEditSheet by remember { mutableStateOf(false) }
    var selectedCard by remember { mutableStateOf<Cards?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    println("cards: $cards")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {
        // --- Search Field ---
        OutlinedTextField(
            value = searchQuery.value,
            onValueChange = { viewModel?.setSearchQuery(it) },
            label = { Text("Search by name") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Icon(
                    Icons.Rounded.Search,
                    "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                unfocusedBorderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                focusedLabelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                unfocusedLabelColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = MaterialTheme.colorScheme.primary,
                unfocusedTextColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        )

        Spacer(Modifier.height(10.dp))

        // --- Category Dropdown ---
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedCategory ?: "All Categories",
                onValueChange = {},
                readOnly = true,
                label = { Text("Filter by Category") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                    focusedLabelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    unfocusedLabelColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = MaterialTheme.colorScheme.primary,
                    unfocusedTextColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(10.dp),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                DropdownMenuItem(
                    text = { Text("All Categories", color = Color.White) },
                    onClick = {
                        viewModel?.setSelectedCategory(null)
                        expanded = false
                    }
                )

                categories?.value?.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category, color = Color.White) },
                        onClick = {
                            selectedCategory = category
                            viewModel.setSelectedCategory(category)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Card List ---
        if (filteredCards?.value?.isEmpty() == true) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No cards found")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredCards!!.value) { card ->
                    CardItem(
                        card = card,
                        onEdit = {
                            selectedCard = it
                            showEditSheet = true
                        },
                        onDelete = { viewModel.deleteCard(it) }
                    )
                }
            }
        }

        if (showEditSheet && selectedCard != null) {
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = { showEditSheet = false },
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                CreateForm(
                    existingCard = selectedCard,
                    onCardUpdated = {
                        viewModel?.updateCard(it)
                        println("Updated card: $it")
                        showEditSheet = false
                    }
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview() {
    MTGSketchPadTheme(darkTheme = true, dynamicColor = false) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            items(sampleCardLists) { card ->
                CardItem(
                    card = card
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}


@Composable
fun CardItem(card: Cards, onEdit: (Cards) -> Unit = {}, onDelete: (Cards) -> Unit = {}) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary.copy(.15f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(card.name, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            Text("Casting Cost: ${card.castingCost}", color = MaterialTheme.colorScheme.primary)
            Text("Type: ${card.cardType}", color = MaterialTheme.colorScheme.primary,)
            Text("Rules: ${card.rules}",color = MaterialTheme.colorScheme.primary,)
            card.additonalRules.forEachIndexed { i, rule ->
                Text("Extra Rule ${i + 1}: $rule", color = MaterialTheme.colorScheme.primary,)
            }
            Text("Category: ${card.category}", color = MaterialTheme.colorScheme.primary,)
            Text("Power/Toughness: ${card.power}/${card.toughness}", color = MaterialTheme.colorScheme.primary,)

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onEdit(card) }
                        .background(
                            MaterialTheme.colorScheme.primary.copy(.1f),
                        )
                        .padding(8.dp)

                ) {
                    Icon(
                        Icons.Default.Create,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDelete(card) }
                        .background(
                            MaterialTheme.colorScheme.primary.copy(.1f),
                        )
                        .padding(8.dp)

                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun StyledOutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            unfocusedBorderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
            focusedLabelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            unfocusedLabelColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.primary,
            unfocusedTextColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        )
    )
}


@Preview
@Composable
fun PreviewCards() {
    MTGSketchPadTheme(darkTheme = true, dynamicColor = false) {
        PreviewCard(sampleCard)
    }
}


@Preview
@Composable
fun PreviewCardsContent() {
    MTGSketchPadTheme(darkTheme = true, dynamicColor = false) {
        PreviewCardContent()
    }
}

@Preview
@Composable
fun MainPageContent() {
    MTGSketchPadTheme(darkTheme = true, dynamicColor = false) {
        MainPagerScreen()
    }
}