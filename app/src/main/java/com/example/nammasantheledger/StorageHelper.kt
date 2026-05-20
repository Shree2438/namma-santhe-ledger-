package com.example.nammasantheledger

import android.content.Context
import com.example.nammasantheledger.model.Customer
import org.json.JSONArray
import org.json.JSONObject

object StorageHelper {

    private const val PREF_NAME = "ledger_pref"
    private const val KEY_CUSTOMERS = "customers"

    fun saveCustomers(context: Context, customers: List<Customer>) {

        val sharedPreferences =
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        val jsonArray = JSONArray()

        customers.forEach {

            val jsonObject = JSONObject()

            jsonObject.put("name", it.name)
            jsonObject.put("phone", it.phone)
            jsonObject.put("amountDue", it.amountDue)

            jsonArray.put(jsonObject)
        }

        sharedPreferences.edit()
            .putString(KEY_CUSTOMERS, jsonArray.toString())
            .apply()
    }

    fun loadCustomers(context: Context): List<Customer> {

        val sharedPreferences =
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        val jsonString =
            sharedPreferences.getString(KEY_CUSTOMERS, null)

        if (jsonString == null) {
            return emptyList()
        }

        val jsonArray = JSONArray(jsonString)

        val customers = mutableListOf<Customer>()

        for (i in 0 until jsonArray.length()) {

            val obj = jsonArray.getJSONObject(i)

            customers.add(
                Customer(
                    name = obj.getString("name"),
                    phone = obj.getString("phone"),
                    amountDue = obj.getDouble("amountDue")
                )
            )
        }

        return customers
    }
}