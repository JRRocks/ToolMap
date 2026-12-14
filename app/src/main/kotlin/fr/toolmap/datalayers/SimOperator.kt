package fr.toolmap.datalayers

import android.content.Context
import android.telephony.TelephonyManager

/**
 * The network code of the SIM card (« 20815 »), without any permission (spec § 4.6), or `null` without a SIM card or
 * telephony.
 */
fun simOperator(context: Context): String? =
    (context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager)
        ?.takeIf { it.simState == TelephonyManager.SIM_STATE_READY }
        ?.simOperator
        ?.takeIf { it.isNotBlank() }
