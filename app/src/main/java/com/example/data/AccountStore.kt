package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class AccountStore(context: Context) {

  private val prefs = context.getSharedPreferences("fluentgram_accounts", Context.MODE_PRIVATE)

  fun loadAccounts(): List<AccountProfile> {
    val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
    return try {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          add(
            AccountProfile(
              id = obj.getString("id"),
              displayName = obj.optString("displayName", "Telegram Account"),
              username = obj.optString("username", "@telegram"),
              phone = obj.optString("phone", ""),
              isDemo = obj.optBoolean("isDemo", false),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveAccounts(accounts: List<AccountProfile>) {
    val array = JSONArray()
    accounts.forEach { account ->
      array.put(
        JSONObject().apply {
          put("id", account.id)
          put("displayName", account.displayName)
          put("username", account.username)
          put("phone", account.phone)
          put("isDemo", account.isDemo)
        }
      )
    }
    prefs.edit().putString(KEY_ACCOUNTS, array.toString()).apply()
  }

  fun loadActiveAccountId(): String? = prefs.getString(KEY_ACTIVE_ACCOUNT_ID, null)

  fun saveActiveAccountId(accountId: String) {
    prefs.edit().putString(KEY_ACTIVE_ACCOUNT_ID, accountId).apply()
  }

  companion object {
    private const val KEY_ACCOUNTS = "accounts_json"
    private const val KEY_ACTIVE_ACCOUNT_ID = "active_account_id"
  }
}
