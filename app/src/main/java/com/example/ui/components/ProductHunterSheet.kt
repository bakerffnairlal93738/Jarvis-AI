package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HuntedProductInfo
import com.example.data.model.ProductStoreLink
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductHunterSheet(
    isOpen: Boolean,
    activeHuntedProduct: HuntedProductInfo?,
    selectedLanguage: String,
    onHuntProduct: (product: String, store: String?) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf(activeHuntedProduct?.query ?: "") }
    var selectedStoreFilter by remember { mutableStateOf(activeHuntedProduct?.selectedStore ?: "All") }

    val isUrdu = selectedLanguage.startsWith("ur")
    val isHindi = selectedLanguage.startsWith("hi")
    val isPunjabi = selectedLanguage.startsWith("pa")

    val popularSearches = remember {
        listOf(
            "Wireless Noise Cancelling Earbuds",
            "Gaming Laptop under 1000",
            "Mechanical RGB Keyboard",
            "Smart Watch with AMOLED",
            "Ultra-Light Running Shoes",
            "65W GaN Fast Charger",
            "Foldable Drone 4K",
            "Ergonomic Office Chair"
        )
    }

    val storePlatforms = remember {
        listOf("All", "Daraz", "Amazon", "AliExpress", "Google Shopping", "eBay", "Walmart")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisDarkNavy,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(JarvisCyan.copy(alpha = 0.2f))
                            .border(1.dp, JarvisCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isUrdu) "اے آئی پروڈکٹ ہنٹر اور ویب شاپنگ"
                                   else if (isHindi) "एआई प्रोडक्ट हंटर एवं शॉपिंग"
                                   else "AI PRODUCT HUNTER & NAVIGATOR",
                            color = JarvisCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isUrdu) "ویب سائٹ خودکار تلاش اور نیویگیشن"
                                   else "AUTONOMOUS E-COMMERCE AGENT",
                            color = JarvisTextDim,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(JarvisCardBg)
                        .testTag("close_product_hunter_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = JarvisTextDim
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("product_search_input"),
                    placeholder = {
                        Text(
                            text = if (isUrdu) "پروڈکٹ کا نام لکھیں (مثلاً سمارٹ واچ، ہیڈ فونز)…"
                                   else if (isHindi) "प्रोडक्ट का नाम लिखें (उदा. स्मार्ट वॉच)…"
                                   else "Product name or model (e.g. Earbuds, Laptop)…",
                            fontSize = 12.sp,
                            color = JarvisTextDim
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(18.dp))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = JarvisCardBg,
                        unfocusedContainerColor = JarvisCardBg,
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisCardBorder,
                        focusedTextColor = JarvisTextPrimary,
                        unfocusedTextColor = JarvisTextPrimary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchQuery.isNotBlank()) {
                                onHuntProduct(searchQuery.trim(), if (selectedStoreFilter == "All") null else selectedStoreFilter)
                            }
                        }
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            onHuntProduct(searchQuery.trim(), if (selectedStoreFilter == "All") null else selectedStoreFilter)
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("execute_product_hunt_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isUrdu) "ڈھونڈو" else "HUNT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Store Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                storePlatforms.forEach { store ->
                    val isSelected = selectedStoreFilter.equals(store, ignoreCase = true)
                    Surface(
                        onClick = {
                            selectedStoreFilter = store
                            if (searchQuery.isNotBlank()) {
                                onHuntProduct(searchQuery.trim(), if (store == "All") null else store)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) JarvisCyan.copy(alpha = 0.25f) else JarvisCardBg,
                        border = BorderStroke(1.dp, if (isSelected) JarvisCyan else JarvisCardBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(JarvisCyan)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = store,
                                color = if (isSelected) JarvisCyan else JarvisTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Content: Active Hunt Result + Store Links + Popular Searches
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Active Hunted Card if available
                if (activeHuntedProduct != null && activeHuntedProduct.query.isNotBlank()) {
                    item {
                        ActiveHuntedProductCard(
                            hunted = activeHuntedProduct,
                            isUrdu = isUrdu,
                            onOpenStoreUrl = { url ->
                                openBrowserUrl(context, url)
                            }
                        )
                    }
                }

                // AI Shopping Guidance Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
                        border = BorderStroke(1.dp, JarvisPurple.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = JarvisPurple, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "خودکار وائس شاپنگ کمانڈز" else "AUTONOMOUS VOICE PROMPTS",
                                    color = JarvisPurple,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isUrdu)
                                    "آپ مائیک پر بولیں: 'مجھے سستے ایئربڈز دراز پر ڈھونڈ کے دو' یا 'Find running shoes on Amazon' — جاروس خود بخود بہترین ڈیل نکال کر براہ راست ویب سائٹ پر کھول دے گا۔"
                                else
                                    "Speak naturally to JARVIS: \"Find me wireless earbuds on Daraz\", \"Find budget laptops on Amazon\", or \"Search sneakers on AliExpress\" — JARVIS will instantly discover the product and navigate you straight to the store page.",
                                color = JarvisTextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                // Popular Searches Section
                item {
                    Text(
                        text = if (isUrdu) "🔥 ٹرینڈنگ پروڈکٹس تلاش کریں" else "🔥 TRENDING PRODUCT SEARCHES",
                        color = JarvisGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }

                items(popularSearches) { suggestion ->
                    Surface(
                        onClick = {
                            searchQuery = suggestion
                            onHuntProduct(suggestion, if (selectedStoreFilter == "All") null else selectedStoreFilter)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = JarvisCardBg,
                        border = BorderStroke(1.dp, JarvisCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = JarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = suggestion,
                                    color = JarvisTextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = JarvisTextDim,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveHuntedProductCard(
    hunted: HuntedProductInfo,
    isUrdu: Boolean,
    onOpenStoreUrl: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_hunted_card"),
        colors = CardDefaults.cardColors(containerColor = JarvisCardBg),
        border = BorderStroke(1.5.dp, JarvisCyan.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(JarvisStatusReady)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUrdu) "تلاش شدہ پروڈکٹ کا نتیجہ" else "MATCHED ON STORE",
                        color = JarvisStatusReady,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = JarvisCyan.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = hunted.selectedStore,
                        color = JarvisCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = hunted.query,
                color = JarvisTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isUrdu) "بہترین قیمتیں، ریٹنگز اور مصدقہ سیلرز براہ راست اسٹور پر دستیاب ہیں۔"
                       else "Verified vendor listings, user reviews, and best active pricing ready for inspection.",
                color = JarvisTextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Launch Store Button
            Button(
                onClick = { onOpenStoreUrl(hunted.storeUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("launch_store_web_button")
            ) {
                Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) "براہ راست ویب سائٹ کھولیں 🚀" else "OPEN ON ${hunted.selectedStore.uppercase()} 🚀",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp
                )
            }

            // Alternative Store Quick Links
            if (hunted.alternativeStores.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isUrdu) "دوسری ویب سائٹس پر بھی دیکھیں:" else "COMPARE ON OTHER STORES:",
                    color = JarvisTextDim,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hunted.alternativeStores.forEach { storeLink ->
                        Surface(
                            onClick = { onOpenStoreUrl(storeLink.url) },
                            shape = RoundedCornerShape(14.dp),
                            color = JarvisObsidian,
                            border = BorderStroke(1.dp, JarvisCardBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = storeLink.storeName,
                                    color = JarvisTextSecondary,
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openBrowserUrl(context: Context, url: String) {
    try {
        val fixedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) "https://$url" else url
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fixedUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback
    }
}
