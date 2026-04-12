package com.example.space4rent

import android.app.Application
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration

class Space4RentApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize RevenueCat
        // Replace "goog_your_api_key" with your actual RevenueCat API Key
        Purchases.configure(
            PurchasesConfiguration.Builder(this, "goog_your_api_key_here").build()
        )
    }
}
