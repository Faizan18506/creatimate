package com.ahelps.app.ui

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.android.billingclient.api.Purchase
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.databinding.FragmentPremiumBinding
import com.ahelps.app.helpers.Constants.WEEKLY
import com.ahelps.app.helpers.Extensions.isDarkThemeOn
import com.ahelps.app.helpers.Extensions.myVisibility
import com.ahelps.app.helpers.Extensions.setOnOneClickListener
import com.ahelps.app.helpers.SharePref
import com.funsol.iap.billing.BillingEventListener
import com.funsol.iap.billing.FunSolBillingHelper
import com.funsol.iap.billing.model.ErrorType
import com.ahelps.app.helpers.Constants.MONTHLY
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.system.exitProcess


@AndroidEntryPoint
class PremiumFragment : BaseFragment() {

    @Inject
    lateinit var pref: SharePref
    private lateinit var binding: FragmentPremiumBinding
    private lateinit var onBackPressedCallback: OnBackPressedCallback
    private var isSplash = false
    var type = 0


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPremiumBinding.inflate(layoutInflater)
        setStatusBarColorStart()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initEvent()

        lifecycleScope.launch(Dispatchers.Main) {
            delay(1500)
            binding.ivBack.myVisibility(true)
        }

        isSplash =
            arguments?.getBoolean("fromSplash") != null && arguments?.getInt("fromSplash") == 1



        onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                findNavController().popBackStack()
            }
        }
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, onBackPressedCallback)
        eventListener()
    }


    private fun setSubs() {
        when (type) {
            1 -> {
                binding.constraintLifePre.setBackgroundResource(R.drawable.border_premium)
                binding.weeklyView.setBackgroundResource(R.drawable.border_premium_3)
                binding.tvSubscriptionText.text = getString(R.string.lifetime_text)
                binding.buyBtnTv.text = getString(R.string.start_free_trial)

            }

            0 -> {
                binding.constraintLifePre.setBackgroundResource(R.drawable.border_premium_3)
                binding.weeklyView.setBackgroundResource(R.drawable.border_premium)
                binding.tvSubscriptionText.text = getString(R.string.lifetime_text)
                binding.buyBtnTv.text = getString(R.string.start_free_trial)
            }
        }

    }


    override fun onDestroyView() {
        arguments?.clear()
        setStatusBarColorEnd()
        super.onDestroyView()
    }

    private fun initEvent() {

        setSubs()
        try {
            val price1 =
                FunSolBillingHelper(requireActivity()).getProductPriceByKey(WEEKLY, "")?.price
            val price2 =
                FunSolBillingHelper(requireActivity()).getProductPriceByKey(MONTHLY,"")?.price

//            yearlyPrice =
//                FunSolBillingHelper(requireActivity()).getProductPriceByKey(YEARLY, "")?.price
//                    ?: "1$"
            binding.tvWeeklyPrice.text = buildString {
                append((price1 ?: "1$"))
                append("/Weekly")
            }
            binding.tvLifeTime.text = buildString {
                append((price2 ?: "5$"))
                append("/LIFETIME")
            }


        } catch (_: Exception) {
        } catch (_: java.lang.Exception) {
        }

        binding.ivBack.setOnOneClickListener(500) {
            findNavController().popBackStack()
        }

        binding.weeklyView.setOnClickListener {
            type = 0
            setSubs()
        }

       binding.buyBtn.setOnClickListener {
            when (type) {
                0 -> FunSolBillingHelper(requireActivity()).subscribe(requireActivity(), WEEKLY, "")
                1 -> FunSolBillingHelper(requireActivity()).subscribe(requireActivity(), MONTHLY, "")
            }
        }

        binding.constraintLifePre.setOnClickListener {
            type = 1
            setSubs()
        }

    }

    private fun goBack() {
            findNavController().popBackStack()

    }



    private fun eventListener() {
        FunSolBillingHelper(requireActivity()).setBillingEventListener(object :
            BillingEventListener {
            override fun onProductsPurchased(purchases: List<Purchase?>) {
                if (purchases.isNotEmpty()) {
                    activity?.let {
                        if (type==0){
                            (it as MainActivity).addImagesCount(50)
                        }else if(type==1){
                            (it as MainActivity).addImagesCount(80)
                        }
                        it.apply {
                            startActivity(Intent(this, MainActivity::class.java))
                            overridePendingTransition(0, 0)
                            finishAffinity()
                            exitProcess(0)
                        }
                    }
                }
            }

            override fun onPurchaseAcknowledged(purchase: Purchase) {}
            override fun onPurchaseConsumed(purchase: Purchase) {

            }

            override fun onBillingError(error: ErrorType) {
                when (error) {

                    ErrorType.CLIENT_NOT_READY -> {}

                    ErrorType.CLIENT_DISCONNECTED -> {}

                    ErrorType.PRODUCT_NOT_EXIST -> {}

                    ErrorType.BILLING_ERROR -> {}

                    ErrorType.USER_CANCELED -> {}

                    ErrorType.SERVICE_UNAVAILABLE -> {}

                    ErrorType.BILLING_UNAVAILABLE -> {}

                    ErrorType.ITEM_UNAVAILABLE -> {}

                    ErrorType.DEVELOPER_ERROR -> {}

                    ErrorType.ERROR -> {}

                    ErrorType.ITEM_ALREADY_OWNED -> {}

                    ErrorType.ITEM_NOT_OWNED -> {}

                    ErrorType.SERVICE_DISCONNECTED -> {}

                    ErrorType.ACKNOWLEDGE_ERROR -> {}

                    ErrorType.ACKNOWLEDGE_WARNING -> {}

                    ErrorType.OLD_PURCHASE_TOKEN_NOT_FOUND -> {}

                    else -> {}

                }
            }
        })
    }

    private fun setStatusBarColorStart() {
        activity?.apply {
            val window: Window = this.window
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                //   window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            } else {
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            }
            //  window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = ContextCompat.getColor(this, R.color.premium_bg)
        }
    }

    @Suppress("DEPRECATION")
    private fun setStatusBarColorEnd() {
        activity?.apply {
            val window: Window = this.window
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            if (!requireContext().isDarkThemeOn()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE or
                            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

                } else {
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE or
                            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

                } else {
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                }
            }

            window.statusBarColor =
                ResourcesCompat.getColor(resources, R.color.toolBarBackgroundColor, null)
            window.navigationBarColor =
                ResourcesCompat.getColor(resources, R.color.backgroundColor, null)
        }
    }
}