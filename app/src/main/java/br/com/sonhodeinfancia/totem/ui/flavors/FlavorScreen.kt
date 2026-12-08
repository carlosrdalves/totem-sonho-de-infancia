package br.com.sonhodeinfancia.totem.ui.flavors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.sonhodeinfancia.totem.data.FLAVORS
import br.com.sonhodeinfancia.totem.data.Flavor
import br.com.sonhodeinfancia.totem.ui.BackButton
import br.com.sonhodeinfancia.totem.ui.FlavorPhoto
import br.com.sonhodeinfancia.totem.ui.formatPrice
import br.com.sonhodeinfancia.totem.ui.rememberAssetImage

/**
 * Os 5 sabores cabem todos na tela, sem rolar (igual ao totem web).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlavorScreen(
    priceCents: Int,
    onSelect: (Flavor) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Escolha a calda",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )
        Text(
            text = formatPrice(priceCents),
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            items(FLAVORS) { flavor ->
                val image = rememberAssetImage(flavor.assetFile)
                Card(
                    onClick = { onSelect(flavor) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FlavorPhoto(
                            image = image,
                            contentDescription = "Sabor ${flavor.name}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        )
                        Text(
                            text = flavor.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
        BackButton(onClick = onBack)
    }
}
