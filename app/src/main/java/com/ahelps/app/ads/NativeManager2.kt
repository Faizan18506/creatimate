package com.ahelps.app.ads

import android.app.Activity
import android.view.View
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout

//import com.google.android.gms.ads.AdListener
//import com.google.android.gms.ads.AdLoader
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.LoadAdError
//import com.google.android.gms.ads.nativead.NativeAd
//import com.google.android.gms.ads.nativead.NativeAdOptions
//import com.google.android.gms.ads.nativead.NativeAdView

class NativeManager2(private val context: Activity) {

//    var adMobNativeAd: NativeAd? = null

    fun loadAdsWithConfiguration(nativeContainer: ConstraintLayout, adMobContainer: FrameLayout, height: Int, adMobId: String, callBack: (Boolean) -> Unit = {}) {
        loadAdMob(nativeContainer, adMobContainer, height, adMobId, callBack)
    }

    private fun showNative(nativeContainer: ConstraintLayout, adMobContainer: FrameLayout, height: Int, adMobId: String, callBack: (Boolean) -> Unit) {
//        if (adMobNativeAd == null) {
//            val builder: AdLoader.Builder = AdLoader.Builder(context.applicationContext, adMobId)
//            val adLoader = builder.forNativeAd { unifiedNativeAd: NativeAd? ->
//                adMobNativeAd = unifiedNativeAd
//            }.withAdListener(object : AdListener() {
//                override fun onAdFailedToLoad(i: LoadAdError) {
//                    super.onAdFailedToLoad(i)
                    nativeContainer.visibility = View.GONE
                    callBack.invoke(false)
//                }
//
//                override fun onAdLoaded() {
//                    super.onAdLoaded()
//                    val privateAD = adMobNativeAd
//                    nativeContainer.visibility = View.VISIBLE
//                    adMobContainer.visibility = View.VISIBLE
//                    populateUnifiedNativeAdView(privateAD, nativeContainer, adMobContainer, height)
//                    adMobNativeAd = null
//                    callBack(true)
//                }
//            }).withNativeAdOptions(NativeAdOptions.Builder().setAdChoicesPlacement(NativeAdOptions.ADCHOICES_BOTTOM_RIGHT).build()).build()
//            adLoader.loadAd(AdRequest.Builder().build())
//        } else {
//            val privateAD = adMobNativeAd
//            nativeContainer.visibility = View.VISIBLE
//            adMobContainer.visibility = View.VISIBLE
//            populateUnifiedNativeAdView(privateAD, nativeContainer, adMobContainer, height)
//            adMobNativeAd = null
//        }
    }

    private fun loadAdMob(nativeContainer: ConstraintLayout, adMobContainer: FrameLayout, height: Int, adMobId: String, callBack: (Boolean) -> Unit) {
        showNative(nativeContainer, adMobContainer, height, adMobId, callBack)

    }

//    @SuppressLint("InflateParams")
//    fun populateUnifiedNativeAdView(nativeAd: NativeAd?, nativeContainer: ConstraintLayout, adMobNativeContainer: FrameLayout, height: Int) {
//        if (nativeAd != null) {
//            nativeContainer.myVisibility(true)
//            adMobNativeContainer.myVisibility(true)
//            val textView = nativeContainer.findViewById<TextView>(R.id.loading_ad)
//            if (textView != null) textView.visibility = View.GONE
//            val inflater = LayoutInflater.from(context)
//            val adView: NativeAdView = when (height) {
//                1 -> {
//                    inflater.inflate(R.layout.admob_native_7_b, null) as NativeAdView
//                }
//
//                else -> {
//                    inflater.inflate(R.layout.admob_native_7_b, null) as NativeAdView
//                }
//            }
//            adMobNativeContainer.visibility = View.VISIBLE
//
//            adMobNativeContainer.removeAllViews()
//            adMobNativeContainer.addView(adView)
////            if (adView.findViewById<MediaView>(R.id.ad_media) != null) {
////                val mediaView: MediaView = adView.findViewById(R.id.ad_media)
////                if (nativeAd.mediaContent == null) {
////                    mediaView.visibility = View.INVISIBLE
////                } else {
////                    adView.mediaView = mediaView
////                }
////            }
//
//            // Set other ad assets.
//            adView.headlineView = adView.findViewById(R.id.ad_headline)
//            adView.bodyView = adView.findViewById(R.id.ad_body)
//            adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
//            adView.iconView = adView.findViewById(R.id.ad_app_icon)
//
//            //Headline
//            if (adView.headlineView != null) {
//                if (nativeAd.headline == null) {
//                    (adView.headlineView as TextView).text = ""
//                    adView.headlineView?.visibility = View.INVISIBLE
//                } else {
//                    (adView.headlineView as TextView).text = nativeAd.headline
//                    (adView.headlineView as TextView).isSelected = true
//                }
//            }
//
//            //Body
//            if (adView.bodyView != null) {
//                if (nativeAd.body == null) {
//                    (adView.bodyView as TextView).text = ""
//                    adView.bodyView?.visibility = View.INVISIBLE
//                } else {
//                    adView.bodyView?.visibility = View.VISIBLE
//                    (adView.bodyView as TextView).text = nativeAd.body
//                }
//            }
//
//            //Call to Action
//            if (adView.callToActionView != null) {
//                if (nativeAd.callToAction == null) {
//                    adView.callToActionView?.visibility = View.INVISIBLE
//                    //if you use image filter view then hide that view with CTA
//                    adView.findViewById<ImageFilterView>(R.id.call_to_action_bg).visibility = View.INVISIBLE
//                } else {
//                    try {
////                        adView.findViewById<ImageFilterView>(R.id.call_to_action_bg)?.let {
////                            it.roundPercent = Constants.ctaRoundness
////                            it.setBackgroundColor(Color.parseColor(Constants.ctaColor))
////                        }
//                    } catch (_: Exception) {
//                    } catch (_: java.lang.Exception) {
//                    }
////                    adView.findViewById<ImageFilterView>(R.id.call_to_action_bg).round = Constants.ctaRoundness
////                    adView.findViewById<ImageFilterView>(R.id.call_to_action_bg).setBackgroundColor(Color.parseColor(Constants.ctaColor))
//                    adView.callToActionView?.visibility = View.VISIBLE
//                    (adView.callToActionView as TextView).text = nativeAd.callToAction
//                }
//            }
//
//            //Icon
//            if (adView.iconView != null) {
//                if (nativeAd.icon == null) {
//                    adView.iconView?.visibility = View.INVISIBLE
//                } else {
//                    (adView.iconView as ImageView).setImageDrawable(nativeAd.icon?.drawable)
//                    adView.iconView?.visibility = View.VISIBLE
//                }
//            }
//
//            //price
//            if (adView.priceView != null) {
//                if (nativeAd.price == null) {
//                    adView.priceView?.visibility = View.GONE
//                } else {
//                    adView.priceView?.visibility = View.GONE
//                    (adView.priceView as TextView).text = nativeAd.price
//                }
//            }
//
//            //Store
//            if (adView.storeView != null) {
//                if (nativeAd.store == null) {
//                    adView.storeView?.visibility = View.GONE
//                } else {
//                    adView.storeView?.visibility = View.GONE
//                    (adView.storeView as TextView).text = nativeAd.store
//                }
//            }
//
//            //Rating
//            if (adView.starRatingView != null) {
//                if (nativeAd.starRating != null) {
//                    (adView.starRatingView as RatingBar).rating = nativeAd.starRating.toString().toFloat()
//                }
//                adView.starRatingView?.visibility = View.GONE
//            }
//
//            //Advertiser
//            if (adView.advertiserView != null) {
//                if (nativeAd.advertiser != null) {
//                    (adView.advertiserView as TextView).text = nativeAd.advertiser
//                }
//                adView.advertiserView?.visibility = View.GONE
//            }
//            adView.setNativeAd(nativeAd)
//        } else {
//            nativeContainer.visibility = View.GONE
//        }
//    }

}