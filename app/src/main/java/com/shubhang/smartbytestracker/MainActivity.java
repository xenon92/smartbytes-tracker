package com.shubhang.smartbytestracker;


import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Locale;

public class MainActivity extends FragmentActivity {

    public static final String SMARTBYTES_WEBPAGE_LINK = "http://122.160.230.125:8080/gbod/";
    public static final String TAG = "SmartbytesTracker";

    public static String sVersionName;

    /**
     * The {@link android.support.v4.view.PagerAdapter} that will provide
     * fragments for each of the sections. We use a
     * {@link android.support.v4.app.FragmentPagerAdapter} derivative, which
     * will keep every loaded fragment in memory. If this becomes too memory
     * intensive, it may be best to switch to a
     * {@link android.support.v4.app.FragmentStatePagerAdapter}.
     */
    SectionsPagerAdapter mSectionsPagerAdapter;

    /**
     * The {@link ViewPager} that will host the section contents.
     */
    ViewPager mViewPager;

    boolean mErrorOccurred = true;

    // The timeout in milliseconds until a connection is established.
    // The default value is zero, that means the timeout is not used.
    int mTimeoutConnection = 2000;

    String mTempString = null;
    String mWebPageContent = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create the adapter that will return a fragment for each of the two
        // primary sections of the app.
        mSectionsPagerAdapter = new SectionsPagerAdapter(
                getSupportFragmentManager());

        // Set up the ViewPager with the sections adapter.
        mViewPager = (ViewPager) findViewById(R.id.pager);
        mViewPager.setAdapter(mSectionsPagerAdapter);

        setActionBarColor();
        // setAppVersionName();


        ParseSmartbytesWebPage obj = new ParseSmartbytesWebPage();
        obj.execute();

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case R.id.action_refresh:
                ParseSmartbytesWebPage obj = new ParseSmartbytesWebPage();
                obj.execute();
                break;

            case R.id.action_exit:
                finish();
                break;

        }
        return true;
    }

    private void setAppVersionName() {

        TextView mVersionNameTextView = (TextView) findViewById(R.id.version_name_textview);

        PackageInfo mPackageInfo;
        try {
            mPackageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            sVersionName = mPackageInfo.versionName;
            mVersionNameTextView.setText(sVersionName);
            Log.i(TAG, "Smartbytes Tracker version = " + sVersionName);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Unable to find Smartbytes Tracker version");
            sVersionName = null;
            mVersionNameTextView.setText(getString(R.string.unable_to_find_version));
        }
    }

    private void setActionBarColor() {
        // Set action bar color to RED
        int mColorRed = getResources().getColor(android.R.color.holo_red_dark);
        getActionBar().setBackgroundDrawable(new ColorDrawable(mColorRed));
    }


    /**
     * A {@link FragmentPagerAdapter} that returns a fragment corresponding to
     * one of the sections/tabs/pages.
     */
    public class SectionsPagerAdapter extends FragmentPagerAdapter {

        public SectionsPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
        }

        @Override
        public Fragment getItem(int position) {
            // getItem is called to instantiate the fragment for the given page.
            Fragment mFragment = new Fragment();
            switch (position) {

                case 0:
                    mFragment = new FragmentMain();
                    break;

                case 1:
                    mFragment = new FragmentDeveloper();
                    break;

                default:
                    break;
            }

            return mFragment;
        }

        @Override
        public int getCount() {
            // Show 2 total pages.
            return 2;
        }

        @Override
        public CharSequence getPageTitle(int position) {

            Locale mLocale = Locale.getDefault();

            switch (position) {
                case 0:
                    return getString(R.string.title_section_main).toUpperCase(mLocale);

                case 1:
                    return getString(R.string.title_section_developer).toUpperCase(mLocale);
            }

            return null;
        }
    }

    public class ParseSmartbytesWebPage extends AsyncTask<Object, Object, Object> {

        InputStream mInputStream;

        @Override
        protected void onPreExecute() {

        }

        @Override
        protected Object doInBackground(Object... arg0) {

            if (isWiFiConnected()) {

                try {
                    HttpClient mHttpClient = new DefaultHttpClient();
                    HttpPost mHttpPost = new HttpPost(SMARTBYTES_WEBPAGE_LINK);
                    HttpParams mHttpParameters = new BasicHttpParams();
                    HttpConnectionParams.setConnectionTimeout(mHttpParameters, mTimeoutConnection);

                    HttpResponse mHttpResponse = null;

                    try {
                        mHttpResponse = mHttpClient.execute(mHttpPost);
                    } catch (ClientProtocolException e) {
                        // TODO Add logging
                        e.printStackTrace();
                    } catch (IOException e) {
                        // TODO Add logging
                        e.printStackTrace();
                    }

                    HttpEntity mHttpEntity = mHttpResponse.getEntity();

                    try {
                        mInputStream = mHttpEntity.getContent();
                    } catch (IllegalStateException e) {
                        // TODO Add logging
                        e.printStackTrace();
                    } catch (IOException e) {
                        // TODO Add logging
                        e.printStackTrace();
                    }

                    try {

                        BufferedReader mBufferedReader = new BufferedReader(new InputStreamReader(mInputStream));

                        while ((mTempString = mBufferedReader.readLine()) != null) {
                            mWebPageContent += mTempString;
                        }

                        mBufferedReader.close();

                    } catch (Exception e) {
                        // TODO: Add logging
                    }

                    mErrorOccurred = false;

                } catch (Exception e) {
                    // TODO: add logging
                    mErrorOccurred = true;
                }

            } else {
                mErrorOccurred = true;
            }

            return 1;
        }

        @Override
        protected void onPostExecute(Object result) {
            super.onPostExecute(result);

            try {

                if (mErrorOccurred) {

                    // TODO: Fix refresh views after connection lost
                    // Overwrite text views with placeholder string to empty the old data
                    // Do it in a new method


                    Toast.makeText(getBaseContext(), getString(R.string.couldnt_retrieve_data),
                            Toast.LENGTH_SHORT).show();
                    Toast.makeText(getBaseContext(), getString(R.string.not_connected_to_airtel),
                            Toast.LENGTH_LONG).show();

                    // TODO: catch exception here to see what's going wrong here
                    // SOMETIMES at the start of the app, this text view is not refreshed
                    // An exception is thrown here
                    TextView mValuePercentageDataUsed = (TextView) findViewById(R.id.value_percentage_data_used);
                    mValuePercentageDataUsed.setText(getString(R.string.not_connected_to_airtel));

                    ProgressBar mProgressBar = (ProgressBar) findViewById(R.id.progressBar1);
                    mProgressBar.setProgress(0);

                } else {
                    parseWebPage();
                }

            } catch (Exception e) {

                //TODO: add logging
            }
        }

        private boolean isWiFiConnected() {

            ConnectivityManager mConnectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo mWifiInfo = mConnectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);

            return mWifiInfo.isConnected();
        }

        public void parseWebPage() {

            String[] strArray = mWebPageContent.split("&nbsp;&nbsp;&nbsp;", 5);

            int mDslIndex = strArray[1].lastIndexOf("</li>");
            String mDslValue = strArray[1].substring(0, mDslIndex);

            TextView mDslValueTextView = (TextView) findViewById(R.id.value_dsl);
            mDslValueTextView.setText(mDslValue);

            int mBalanceDataIndex = strArray[2].indexOf("&nbsp");
            String mBalanceValue = strArray[2].substring(0, mBalanceDataIndex);

            TextView mBalanceValueTextView = (TextView) findViewById(R.id.value_balance);
            mBalanceValueTextView.setText(mBalanceValue);

            int mDataLimitIndex = strArray[3].indexOf("&nbsp");
            String mDataLimitValue = strArray[3].substring(0, mDataLimitIndex);

            TextView mDataLimitValueTextView = (TextView) findViewById(R.id.value_limit);
            mDataLimitValueTextView.setText(mDataLimitValue);

            int mDaysLeftIndex = strArray[4].indexOf("</li>");
            String mDaysLeftValue = strArray[4].substring(0, mDaysLeftIndex);

            TextView mDaysLeftValueTextView = (TextView) findViewById(R.id.value_daysleft);
            mDaysLeftValueTextView.setText(mDaysLeftValue);

            float mPercentageDataUsed =
                    ((Float.parseFloat(mDataLimitValue) - Float.parseFloat(mBalanceValue))
                            / Float.parseFloat(mDataLimitValue)) * 100;

            ProgressBar progressbar = (ProgressBar) findViewById(R.id.progressBar1);
            progressbar.setProgress((int) mPercentageDataUsed);
            progressbar.getProgressDrawable().setColorFilter(Color.GREEN, PorterDuff.Mode.MULTIPLY);

            TextView mPercentageDataUsedTextView = (TextView) findViewById(R.id.value_percentage_data_used);
            mPercentageDataUsedTextView.setText(getString(R.string.you_have_used) + " " + (int) mPercentageDataUsed + getString(R.string.percentage_of_total_data));

        }

    }

}
