package aneiros.vweather.service;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.location.Address;
import android.location.Location;

import java.util.List;

import static aneiros.vweather.utils.LogToFile.appendLog;

public class SearchActivityProcessResultFromAddressResolution implements ProcessResultFromAddressResolution {

    public static final String TAG = "SearchActivityProcessResultFromAddressResolution";

    private final Context context;
    private final Intent sendIntent;
    private ProgressDialog mProgressDialog;

    public SearchActivityProcessResultFromAddressResolution(Context context,
                                                            Intent sendIntent,
                                                            ProgressDialog mProgressDialog) {
        this.context = context;
        this.sendIntent = sendIntent;
        this.mProgressDialog = mProgressDialog;
    }

    public void processAddresses(Location location, List<Address> addresses) {
        if (mProgressDialog != null) {
            mProgressDialog.dismiss();
            mProgressDialog = null;
        }
        appendLog(context, TAG, "processUpdateOfLocation:addresses:", addresses);
        Address address = ((addresses != null) && (!addresses.isEmpty())) ? addresses.get(0) : null;
        aneiros.vweather.events.AppEventsBus.postAddressResolution(address);
    }

    @Override
    public void processCanceledRequest(Context context) {
        processAddresses(null, null);
    }
}
