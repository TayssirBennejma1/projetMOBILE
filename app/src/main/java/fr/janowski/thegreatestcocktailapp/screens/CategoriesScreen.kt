package fr.janowski.thegreatestcocktailapp.screens

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import fr.janowski.thegreatestcocktailapp.DrinksActivity
import fr.janowski.thegreatestcocktailapp.dataClasses.CategoryListResponse
import fr.janowski.thegreatestcocktailapp.dataClasses.CocktailResponse
import fr.janowski.thegreatestcocktailapp.dataClasses.DrinkCategory
import fr.janowski.thegreatestcocktailapp.models.AppBarState
import fr.janowski.thegreatestcocktailapp.network.ApiClient
import retrofit2.Call
import retrofit2.Response

@Composable
fun CategoriesScreen(modifier: Modifier, onComposing: (AppBarState) -> Unit) {
    val context = LocalContext.current
    var categories = remember { mutableStateOf<List<DrinkCategory>?>(null) }

    LaunchedEffect(Unit) {
        onComposing(
            AppBarState("Categories")
        )
        val call = ApiClient.retrofit.getCategories()
        call.enqueue(object : retrofit2.Callback<CategoryListResponse> {
            override fun onResponse(
                call: Call<CategoryListResponse>,
                response: Response<CategoryListResponse>
            ) {
                categories.value = response?.body()?.drinks
            }

            override fun onFailure(call: Call<CategoryListResponse>, t: Throwable) {
                Log.e("request", "getrandom failed ${t?.message}")
            }
        })
    }
    categories.value?.let { list ->
        LazyColumn(
            modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(list) { category ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(context, DrinksActivity::class.java)
                            intent.putExtra(DrinksActivity.CATEGORY, category.strCategory)
                            context.startActivity(intent)
                        },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = category.strCategory ?: "",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Découvrir les cocktails de cette catégorie",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}