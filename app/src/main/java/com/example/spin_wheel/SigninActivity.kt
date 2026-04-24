package com.example.spin_wheel

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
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

class SigninActivity : AppCompatActivity() {

    private var mInterstitialAd: InterstitialAd? = null
    private var mRewardedInterstitialAd: RewardedInterstitialAd? = null
    private var touchCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signin)

        loadAd()
        loadRewardedAd()

        val signinBtn = findViewById<Button>(R.id.signin_btn)
        val signupLink = findViewById<TextView>(R.id.signup_link)
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)

        signinBtn.setOnClickListener {
            val emailInput = email.text.toString().trim()
            val passwordInput = password.text.toString().trim()

            val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
            val savedEmail = prefs.getString("email", "")
            val savedPassword = prefs.getString("password", "")

            if (emailInput == savedEmail && passwordInput == savedPassword && emailInput.isNotEmpty()) {
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                showAdAndNext()
            } else {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
                showAdOnly()
            }
        }

        signupLink.setOnClickListener {
            showAdAndNextSignup()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev?.action == MotionEvent.ACTION_DOWN) {
            touchCount++
            if (touchCount % 3 == 0) { // Show ad every 3 touches anywhere on screen
                showAdOnly()
            }
        }
        return super.dispatchTouchEvent(ev)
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

    private fun showAdOnly() {
        if (mRewardedInterstitialAd != null) {
            mRewardedInterstitialAd?.show(this) {
                mRewardedInterstitialAd = null
                loadRewardedAd()
            }
        } else if (mInterstitialAd != null) {
            mInterstitialAd?.show(this)
            mInterstitialAd = null
            loadAd()
        }
    }

    private fun showAdAndNext() {
        if (mRewardedInterstitialAd != null) {
            mRewardedInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    startActivity(Intent(this@SigninActivity, LoanActivity::class.java))
                    finish()
                }
            }
            mRewardedInterstitialAd?.show(this) {}
        } else if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    startActivity(Intent(this@SigninActivity, LoanActivity::class.java))
                    finish()
                }
            }
            mInterstitialAd?.show(this)
        } else {
            startActivity(Intent(this, LoanActivity::class.java))
            finish()
        }
    }

    private fun showAdAndNextSignup() {
        if (mRewardedInterstitialAd != null) {
            mRewardedInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mRewardedInterstitialAd = null
                    loadRewardedAd()
                    startActivity(Intent(this@SigninActivity, SignupActivity::class.java))
                }
            }
            mRewardedInterstitialAd?.show(this) {}
        } else if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mInterstitialAd = null
                    loadAd()
                    startActivity(Intent(this@SigninActivity, SignupActivity::class.java))
                }
            }
            mInterstitialAd?.show(this)
        } else {
            startActivity(Intent(this@SigninActivity, SignupActivity::class.java))
        }
    }
}
