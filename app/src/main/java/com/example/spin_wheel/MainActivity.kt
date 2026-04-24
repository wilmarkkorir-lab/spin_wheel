package com.example.spin_wheel

import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.view.animation.RotateAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private var mInterstitialAd: InterstitialAd? = null
    private var mRewardedInterstitialAd: RewardedInterstitialAd? = null
    private var coins = 0
    private var isFirstAdShowed = false

    private lateinit var coinText: TextView
    private lateinit var resultText: TextView
    private lateinit var wheelView: ImageView
    private lateinit var adViews: List<AdView>
    private lateinit var doubleBtn: Button
    private var lastWinAmount = 0

    private lateinit var soundPool: SoundPool
    private var soundSpin: Int = 0
    private var soundWin: Int = 0
    private var soundBox: Int = 0
    private lateinit var vibrator: Vibrator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        coinText = findViewById(R.id.coinText)
        resultText = findViewById(R.id.resultText)
        wheelView = findViewById(R.id.wheelView)
        
        val adIds = listOf(R.id.adView1, R.id.adView2, R.id.adView3, R.id.adView4, R.id.adView5, R.id.adView6, R.id.adView7, R.id.adView8)
        adViews = adIds.map { findViewById(it) }

        // Initialize Ads and start loading immediately for maximum speed
        MobileAds.initialize(this) {}
        loadAllAds()
        
        initSounds()
        vibrator = getSystemService(Vibrator::class.java)!!

        val spinBtn = findViewById<Button>(R.id.spinBtn)
        doubleBtn = findViewById(R.id.doubleBtn)
        val loanBtn = findViewById<Button>(R.id.loanBtn)
        
        loanBtn.setOnClickListener {
            startActivity(Intent(this, LoanActivity::class.java))
        }
        
        doubleBtn.setOnClickListener {
            if (mRewardedInterstitialAd != null) {
                showRewardedAd {
                    coins += lastWinAmount // Add the same amount again
                    coinText.text = "💰 Coins: $coins"
                    doubleBtn.visibility = View.GONE
                    resultText.text = "🔥 WIN DOUBLED!"
                    showAd {} // Ad after doubling
                }
            }
        }
        val boxes = listOf<Button>(
            findViewById(R.id.box1),
            findViewById(R.id.box2),
            findViewById(R.id.box3),
            findViewById(R.id.box4),
            findViewById(R.id.box5),
            findViewById(R.id.box6)
        )

        spinBtn.setOnClickListener {
            if (mRewardedInterstitialAd != null) {
                showRewardedAd { spinWheel() }
            } else {
                // Force interstitial if rewarded isn't ready
                showAd { 
                    spinWheel()
                    loadRewardedAd()
                }
            }
        }

        boxes.forEach { box ->
            box.setOnClickListener {
                showAd { openBox(box) }
            }
        }
    }

    private fun initSounds() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        // These will load if files exist in res/raw/
        // soundSpin = soundPool.load(this, R.raw.spin, 1)
        // soundWin = soundPool.load(this, R.raw.win, 1)
        // soundBox = soundPool.load(this, R.raw.box_burst, 1)
    }

    private fun playSound(soundId: Int) {
        if (soundId != 0) {
            soundPool.play(soundId, 1f, 1f, 0, 0, 1f)
        }
    }

    private fun vibrate(duration: Long) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    }

    private fun loadAllAds() {
        val adRequest = AdRequest.Builder().build()
        
        // Load all Banners
        adViews.forEach { adView ->
            adView.loadAd(adRequest)
            adView.adListener = object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e("AdMob", "Banner error: ${error.message}. Code: ${error.code}")
                    // Retry after 5s
                    adView.postDelayed({ adView.loadAd(AdRequest.Builder().build()) }, 5000)
                }
            }
        }
        
        loadAd()
        loadRewardedAd()
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()
        RewardedInterstitialAd.load(
            this,
            "ca-app-pub-7212399669133407/4342753071",
            adRequest,
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    mRewardedInterstitialAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    mRewardedInterstitialAd = null
                    Log.e("AdMob", "Rewarded failed: ${error.message}")
                    // Retry after 5 seconds
                    wheelView.postDelayed({ loadRewardedAd() }, 5000)
                }
            }
        )
    }

    private fun showRewardedAd(onFinish: () -> Unit) {
        mRewardedInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                mRewardedInterstitialAd = null
                loadRewardedAd()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                mRewardedInterstitialAd = null
                loadRewardedAd()
                onFinish()
            }
        }
        mRewardedInterstitialAd?.show(this) {
            coins += 100 
            coinText.text = "💰 Coins: $coins"
            onFinish()
        }
    }

    private fun loadAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this,
            "ca-app-pub-7212399669133407/2791663952",
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    mInterstitialAd = ad
                    if (!isFirstAdShowed) {
                        isFirstAdShowed = true
                        showAd {}
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    mInterstitialAd = null
                    Log.e("AdMob", "Interstitial failed: ${error.message}")
                    // Retry after 5 seconds
                    wheelView.postDelayed({ loadAd() }, 5000)
                }
            }
        )
    }

    private fun showAd(onFinish: () -> Unit) {
        if (mInterstitialAd == null) {
            loadAd()
            onFinish()
            return
        }
        mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                mInterstitialAd = null
                loadAd()
                onFinish()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                mInterstitialAd = null
                loadAd()
                onFinish()
            }
        }
        mInterstitialAd?.show(this)
    }

    private fun spinWheel() {
        playSound(soundSpin)
        vibrate(100)
        val rotate = RotateAnimation(0f, 3600f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
        rotate.duration = 2000
        rotate.fillAfter = true
        rotate.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(p0: Animation?) {}
            override fun onAnimationRepeat(p0: Animation?) {}
            override fun onAnimationEnd(p0: Animation?) {
                playSound(soundWin)
                vibrate(500)
                val rewards = listOf("50 Coins", "100 Coins", "500 Coins", "BIG GIFT 🎁", "MEGA GIFT 💎", "Jackpot 💰")
                val result = rewards[Random.nextInt(rewards.size)]
                resultText.text = "🎡 $result"
                
                var currentWin = 0
                when {
                    result.contains("50 Coins") -> currentWin = 50
                    result.contains("100 Coins") -> currentWin = 100
                    result.contains("500 Coins") -> currentWin = 500
                    result.contains("BIG GIFT") -> currentWin = 1000
                    result.contains("MEGA GIFT") -> currentWin = 5000
                    result.contains("Jackpot") -> currentWin = 10000
                }
                
                coins += currentWin
                lastWinAmount = currentWin
                coinText.text = "💰 Coins: $coins"
                
                // Show double button if ad is ready
                if (mRewardedInterstitialAd != null) {
                    doubleBtn.visibility = View.VISIBLE
                }

                // Show interstitial frequently after spin
                showAd {}
            }
        })
        wheelView.startAnimation(rotate)
    }

    private fun openBox(box: Button) {
        playSound(soundBox)
        vibrate(50)
        
        // Burst animation for the box
        val burst = AnimationUtils.loadAnimation(this, R.anim.burst)
        box.startAnimation(burst)
        
        val rewards = listOf("100 Coins", "200 Coins", "500 Coins", "SUPER GIFT 📦", "ULTRA GIFT 🔥", "MYSTERY BOX ❓")
        val result = rewards[Random.nextInt(rewards.size)]
        resultText.text = "💥 $result"
        val boxName = resources.getResourceEntryName(box.id)
        val giftId = resources.getIdentifier("gift" + boxName.substring(3), "id", packageName)
        val giftView = findViewById<TextView>(giftId)
        
        box.visibility = View.INVISIBLE
        box.isEnabled = false

        giftView?.apply {
            visibility = View.VISIBLE
            startAnimation(AnimationUtils.loadAnimation(this@MainActivity, R.anim.box_pop))
            text = when {
                result.contains("Coins") -> "💰"
                result.contains("SUPER") -> "📦"
                result.contains("ULTRA") -> "🔥"
                result.contains("MYSTERY") -> "❓"
                else -> "✨"
            }
        }
        when {
            result.contains("100 Coins") -> coins += 100
            result.contains("200 Coins") -> coins += 200
            result.contains("500 Coins") -> coins += 500
            result.contains("SUPER GIFT") -> coins += 1500
            result.contains("ULTRA GIFT") -> coins += 3000
            result.contains("MYSTERY BOX") -> coins += 7000
        }
        coinText.text = "💰 Coins: $coins"
        
        // Show ad after winning from a box
        showAd {}
    }

    override fun onPause() {
        adViews.forEach { it.pause() }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adViews.forEach { it.resume() }
        showAd {} // Ad every time app resumed
    }

    override fun onDestroy() {
        adViews.forEach { it.destroy() }
        super.onDestroy()
        soundPool.release()
    }
}
