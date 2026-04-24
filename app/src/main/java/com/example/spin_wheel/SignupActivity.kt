package com.example.spin_wheel

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.AdError

import com.google.android.gms.ads.MobileAds

class SignupActivity : AppCompatActivity() {

    private var mInterstitialAd: InterstitialAd? = null
    private var mRewardedInterstitialAd: RewardedInterstitialAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        MobileAds.initialize(this) {}
        loadAd()
        loadRewardedAd()

        val signupBtn = findViewById<Button>(R.id.signup_btn)
        val loginLink = findViewById<TextView>(R.id.login_link)
        
        val username = findViewById<EditText>(R.id.username)
        val email = findViewById<EditText>(R.id.email)
        val phone = findViewById<EditText>(R.id.phone)
        val password = findViewById<EditText>(R.id.password)

        signupBtn.setOnClickListener {
            val user = username.text.toString()
            val emailText = email.text.toString()
            val phoneText = phone.text.toString()
            
            if (user.isNotEmpty() && emailText.isNotEmpty() && password.text.isNotEmpty()) {
                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                prefs.edit().apply {
                    putString("name", user)
                    putString("email", emailText)
                    putString("phone", phoneText)
                    putString("password", password.text.toString())
                    apply()
                }
                
                Toast.makeText(this, "Welcome $user! Account Created.", Toast.LENGTH_SHORT).show()
                showAdAndNext()
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }

        loginLink.setOnClickListener {
            showAdAndNext()
        }
    }

    private fun loadAd() {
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

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()
        RewardedInterstitialAd.load(this, "ca-app-pub-7212399669133407/4342753071", adRequest,
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    mRewardedInterstitialAd = ad
                }
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    mRewardedInterstitialAd = null
                }
            })
    }

    private fun showAdAndNext() {
        if (mRewardedInterstitialAd != null) {
            mRewardedInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mRewardedInterstitialAd = null
                    loadRewardedAd()
                    startActivity(Intent(this@SignupActivity, SigninActivity::class.java))
                    finish()
                }
            }
            mRewardedInterstitialAd?.show(this) {}
        } else if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mInterstitialAd = null
                    loadAd()
                    startActivity(Intent(this@SignupActivity, SigninActivity::class.java))
                    finish()
                }
            }
            mInterstitialAd?.show(this)
        } else {
            startActivity(Intent(this, SigninActivity::class.java))
            finish()
        }
    }
}
