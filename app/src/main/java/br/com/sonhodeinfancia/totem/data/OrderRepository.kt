package br.com.sonhodeinfancia.totem.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "totem")

/**
 * Persistência local (tudo fica no aparelho, sem servidor):
 * - número da próxima ficha (sequencial, não zera ao reiniciar);
 * - preço do sorvete (editável na área do operador);
 * - PIN do operador;
 * - pedidos registrados (JSON).
 */
class OrderRepository(private val context: Context) {

    private val keyNextFicha = intPreferencesKey("next_ficha")
    private val keyPrice = intPreferencesKey("price_cents")
    private val keyPin = stringPreferencesKey("pin")
    private val keyOrders = stringPreferencesKey("orders_json")

    /** Reserva o próximo número de ficha (e já avança o contador). */
    suspend fun reserveFichaNumber(): Int {
        val current = context.dataStore.data.map { it[keyNextFicha] ?: 1 }.first()
        context.dataStore.edit { prefs -> prefs[keyNextFicha] = current + 1 }
        return current
    }

    suspend fun getPriceCents(): Int =
        context.dataStore.data.map { it[keyPrice] ?: DEFAULT_PRICE_CENTS }.first()

    suspend fun setPriceCents(cents: Int) {
        context.dataStore.edit { prefs -> prefs[keyPrice] = cents }
    }

    suspend fun getPin(): String =
        context.dataStore.data.map { it[keyPin] ?: DEFAULT_PIN }.first()

    suspend fun setPin(pin: String) {
        context.dataStore.edit { prefs -> prefs[keyPin] = pin }
    }

    suspend fun saveOrder(order: Order) {
        val orders = getOrders().toMutableList()
        orders.add(0, order)
        val trimmed = orders.take(MAX_ORDERS_KEPT)
        context.dataStore.edit { prefs ->
            prefs[keyOrders] = JSONArray(trimmed.map { orderToJson(it) }).toString()
        }
    }

    suspend fun updateOrderStatus(fichaNumber: Int, status: OrderStatus) {
        val orders = getOrders().map {
            if (it.fichaNumber == fichaNumber) it.copy(status = status.name) else it
        }
        context.dataStore.edit { prefs ->
            prefs[keyOrders] = JSONArray(orders.map { orderToJson(it) }).toString()
        }
    }

    suspend fun getOrders(): List<Order> {
        val raw = context.dataStore.data.map { it[keyOrders] ?: "[]" }.first()
        val list = mutableListOf<Order>()
        val array = JSONArray(raw)
        for (i in 0 until array.length()) {
            orderFromJson(array.getJSONObject(i))?.let { list.add(it) }
        }
        return list
    }

    private fun orderToJson(order: Order): JSONObject = JSONObject().apply {
        put("fichaNumber", order.fichaNumber)
        put("flavorId", order.flavorId)
        put("flavorName", order.flavorName)
        put("amountCents", order.amountCents)
        put("paymentMethod", order.paymentMethod)
        put("transactionCode", order.transactionCode)
        put("transactionId", order.transactionId)
        put("timestampMillis", order.timestampMillis)
        put("status", order.status)
    }

    private fun orderFromJson(json: JSONObject): Order? = try {
        Order(
            fichaNumber = json.getInt("fichaNumber"),
            flavorId = json.getString("flavorId"),
            flavorName = json.getString("flavorName"),
            amountCents = json.getInt("amountCents"),
            paymentMethod = json.getString("paymentMethod"),
            transactionCode = if (json.isNull("transactionCode")) null else json.getString("transactionCode"),
            transactionId = if (json.isNull("transactionId")) null else json.getString("transactionId"),
            timestampMillis = json.getLong("timestampMillis"),
            status = json.getString("status")
        )
    } catch (e: Exception) {
        null
    }

    companion object {
        const val DEFAULT_PRICE_CENTS = 1000 // R$ 10,00
        const val DEFAULT_PIN = "1234"
        const val MAX_ORDERS_KEPT = 200
    }
}
