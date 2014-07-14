/**
 * 
 */
package com.shubhang.smartbytestracker;



import android.support.v4.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/**
 * @author Shubhang
 *
 */
public class FragmentDeveloper extends Fragment {

	
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
		
		//container.setBackgroundColor(Color.RED);
		View rootView = inflater.inflate(R.layout.fragment_developer, container, false);
      	
        return rootView;
	
	
	
}
}
