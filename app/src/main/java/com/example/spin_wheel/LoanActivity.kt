package com.example.spin_wheel

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class LoanActivity : AppCompatActivity() {

    private var mInterstitialAd: InterstitialAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loan)

        loadInterstitialAd()
        loadBanners()

        val fullName = findViewById<EditText>(R.id.fullName)
        val phone = findViewById<EditText>(R.id.phone)
        val email = findViewById<EditText>(R.id.email)
        val amount = findViewById<EditText>(R.id.amount)
        val termsCheckbox = findViewById<CheckBox>(R.id.termsCheckbox)
        val privacyCheckbox = findViewById<CheckBox>(R.id.privacyCheckbox)
        val submitBtn = findViewById<Button>(R.id.submitBtn)

        // Fast Auto-fill
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        fullName.setText(prefs.getString("name", ""))
        email.setText(prefs.getString("email", ""))
        phone.setText(prefs.getString("phone", ""))

        submitBtn.setOnClickListener {
            val emailText = email.text.toString().trim()
            val phoneText = phone.text.toString().trim()
            
            if (fullName.text.isEmpty() || phoneText.isEmpty() || amount.text.isEmpty() || emailText.isEmpty()) {
                Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show()
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show()
            } else if (phoneText.length != 9) {
                Toast.makeText(this, "Enter 9-digit Morocco number", Toast.LENGTH_SHORT).show()
            } else if (!termsCheckbox.isChecked || !privacyCheckbox.isChecked) {
                Toast.makeText(this, "Accept agreements", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Thank you for joining! Please wait for 30 minutes as we process your information.", Toast.LENGTH_LONG).show()
                showAdAndFinish()
            }
        }
    }

    private fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(this, "ca-app-pub-7212399669133407/2791663952", adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    mInterstitialAd = interstitialAd
                }
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    mInterstitialAd = null
                }
            })
    }

    private fun loadBanners() {
        val adRequest = AdRequest.Builder().build()
        findViewById<AdView>(R.id.adViewTop).loadAd(adRequest)
        findViewById<AdView>(R.id.adViewMid1).loadAd(adRequest)
        findViewById<AdView>(R.id.adViewMid2).loadAd(adRequest)
        findViewById<AdView>(R.id.adViewBottom).loadAd(adRequest)
    }

    private fun showAdAndFinish() {
        if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    startActivity(Intent(this@LoanActivity, MainActivity::class.java))
                    finish()
                }
            }
            mInterstitialAd?.show(this)
        } else {
            // If ad not ready, load it again and go to next screen
            loadInterstitialAd()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
