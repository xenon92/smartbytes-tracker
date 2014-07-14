package com.shubhang.smartbytestracker;



import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Locale;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.jsoup.nodes.Document;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends FragmentActivity {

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
	

	
	String StringBuffer;
	   String stringText = "";
	   int check = 1;
	   boolean error = true;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		// Create the adapter that will return a fragment for each of the three
		// primary sections of the app.
		mSectionsPagerAdapter = new SectionsPagerAdapter(
				getSupportFragmentManager());

		// Set up the ViewPager with the sections adapter.
		mViewPager = (ViewPager) findViewById(R.id.pager);
		mViewPager.setAdapter(mSectionsPagerAdapter);
		
		Toast.makeText(getBaseContext(), "Welcome", Toast.LENGTH_SHORT).show();
		
		
		 ParseingWebpage2 obj =  new ParseingWebpage2();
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
				 ParseingWebpage2 obj =  new ParseingWebpage2();
				   
				     obj.execute();
				break;
				
			case R.id.action_exit:
				finish();

			}

			return true;
		}
	    



	/**
	 * A {@link FragmentPagerAdapter} that returns a fragment corresponding to
	 * one of the sections/tabs/pages.
	 */
	public class SectionsPagerAdapter extends FragmentPagerAdapter {

		public SectionsPagerAdapter(FragmentManager fm) {
			super(fm);
		}

		@Override
		public Fragment getItem(int position) {
			// getItem is called to instantiate the fragment for the given page.
			// Return a DummySectionFragment (defined as a static inner class
			// below) with the page number as its lone argument.
			 Fragment fragment = new Fragment();  
     	    switch (position) {  
     	    case 0:  
     	        return fragment = new FragmentMain();  
     	    case 1:  
     	        return fragment = new FragmentDeveloper();  
     	   
     	    default:  
     	        break;  
     	    }  
     	    return fragment;  
		}

		@Override
		public int getCount() {
			// Show 2 total pages.
			return 2;
		}

		@Override
		public CharSequence getPageTitle(int position) {
			Locale l = Locale.getDefault();
			switch (position) {
			case 0:
				return getString(R.string.title_section_main).toUpperCase(l);
			case 1:
				return getString(R.string.title_section_developer).toUpperCase(l);
			
			}
			return null;
		}
	}

	public class ParseingWebpage2 extends AsyncTask<Object, Object, Object> {
		
		Document doc;
		InputStream ip;
		
		
		
	
		
		@Override
		protected void onPreExecute() 
		{
			
		}

		@Override
		protected Object doInBackground(Object... arg0) {
			// TODO Auto-generated method stub
			
			
			
			
			ConnectivityManager connManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
			NetworkInfo mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);

			if (mWifi.isConnected()) {
				
				
				try{
					HttpClient httpclient = new DefaultHttpClient();
					
					HttpPost httppost = new HttpPost("http://122.160.230.125:8080/gbod/");

					
					 HttpParams httpParameters = new BasicHttpParams();
			         // Set the timeout in milliseconds until a connection is established.
			         // The default value is zero, that means the timeout is not used. 
			         int timeoutConnection = 2000;

			         HttpConnectionParams.setConnectionTimeout(httpParameters, timeoutConnection);

			         
			         
					HttpResponse httpresponse = null;
					try {
						 httpresponse = httpclient.execute(httppost);
					} catch (ClientProtocolException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					
					HttpEntity entity = httpresponse.getEntity();
					
					
					try {
						 ip = entity.getContent();
					} catch (IllegalStateException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					
					
					try{
						
						BufferedReader reader = new BufferedReader(new InputStreamReader(ip));
						 while ((StringBuffer = reader.readLine()) != null) {
				    		   stringText += StringBuffer;   
				    	   }
				    	   reader.close();
						
				}catch(Exception e){
						
						
					}
					
					error = false;
					
			}catch(Exception e){
				
				error = true;
				
			}
				
			   
			}
			else
				error=true;

			
			
			return 1;
		}
		
		
		
		@Override
		protected void onPostExecute(Object result) {
			// TODO Auto-generated method stub
			super.onPostExecute(result);
		
			try {
			if(error==true){
				
				Toast.makeText(getBaseContext(), "Couldn't retrieve data", Toast.LENGTH_SHORT).show();
				Toast.makeText(getBaseContext(), "Make sure you are connected to an Airtel Network", Toast.LENGTH_LONG).show();
				
				
				TextView dslview = (TextView)findViewById(R.id.value_dsl);
				dslview.setText("");
				
				TextView balanceview = (TextView)findViewById(R.id.value_balance);
				balanceview.setText("");
				

				TextView limitview = (TextView)findViewById(R.id.value_limit);
				limitview.setText("");
				
				TextView daysleftview = (TextView)findViewById(R.id.value_daysleft);
				daysleftview.setText("");
				
				ProgressBar progressbar = (ProgressBar) findViewById(R.id.progressBar1);
				progressbar.setProgress(0);
				
				TextView percentagedatausedview = (TextView)findViewById(R.id.value_percentagedataused);
				percentagedatausedview.setText("Not connected to an Airtel Network");
					
				
				
				
			}
			else
			{
				analyze("at");
				
			}
			
			}catch(Exception e){
				
			}
		}
		
		public String analyze(String s1){
			
			String[] strArray = stringText.split("&nbsp;&nbsp;&nbsp;",5);
			
			
			int lastindex1 = strArray[1].lastIndexOf("</li>");
			String dsl = strArray[1].substring(0,lastindex1);
			
			
			
			TextView dslview = (TextView)findViewById(R.id.value_dsl);
			dslview.setText(dsl);
			
			
			
			
			
			
			
			
			

			int lastindex2 = strArray[2].indexOf("&nbsp");
			String balance = strArray[2].substring(0,lastindex2);
			
			
			
			TextView balanceview = (TextView)findViewById(R.id.value_balance);
			balanceview.setText(balance);
			
			
			
			
			
			
			
			int lastindex3 = strArray[3].indexOf("&nbsp");
			String limit = strArray[3].substring(0,lastindex3);
			
			
			TextView limitview = (TextView)findViewById(R.id.value_limit);
			limitview.setText(limit);
			
			
			
			
			
			
			
			
			
			
			int lastindex4 = strArray[4].indexOf("</li>");
			String daysleft = strArray[4].substring(0,lastindex4);
			
			
			TextView daysleftview = (TextView)findViewById(R.id.value_daysleft);
			daysleftview.setText(daysleft);
			
			
			
			
			float percentageused;
			
			percentageused = ((Float.parseFloat(limit)-Float.parseFloat(balance))/Float.parseFloat(limit))*100;
			
			int percentageusedint = (int)percentageused;
			
		ProgressBar progressbar = (ProgressBar) findViewById(R.id.progressBar1);
		progressbar.setProgress(percentageusedint);
			
		TextView percentagedatausedview = (TextView)findViewById(R.id.value_percentagedataused);
		percentagedatausedview.setText("You have used " + percentageusedint + "% of Total Data");
			
			return s1;
		}
		
		
		
	}

}
