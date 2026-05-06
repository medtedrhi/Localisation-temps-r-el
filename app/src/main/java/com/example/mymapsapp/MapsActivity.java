package com.example.mymapsapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    // This number identifies the location permission request result.
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 200;

    // This variable stores the Google Map after it is ready.
    private GoogleMap mMap;

    // This variable stores the LocationManager used to receive location updates.
    private LocationManager locationManager;

    // This variable stores one moving marker for the user's current position.
    private Marker currentMarker;

    // This listener receives location changes from the Android LocationManager.
    private final LocationListener locationListener = new LocationListener() {
        // This method is called each time Android gives us a new location.
        @Override
        public void onLocationChanged(@NonNull Location location) {
            // This line gets the latitude from the new location.
            double latitude = location.getLatitude();

            // This line gets the longitude from the new location.
            double longitude = location.getLongitude();

            // This line creates a Google Maps position object from latitude and longitude.
            LatLng position = new LatLng(latitude, longitude);

            // This line checks if the marker does not exist yet.
            if (currentMarker == null) {
                // This line creates the first marker at the current position.
                currentMarker = mMap.addMarker(new MarkerOptions().position(position).title("Position actuelle"));
            } else {
                // This line moves the existing marker instead of creating a new one.
                currentMarker.setPosition(position);
            }

            // This line moves and zooms the camera to the current position.
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 15f));

            // This line shows the latitude and longitude in a Toast message.
            Toast.makeText(MapsActivity.this, "Latitude: " + latitude + ", Longitude: " + longitude, Toast.LENGTH_SHORT).show();
        }

        // This method is called when a location provider is disabled.
        @Override
        public void onProviderDisabled(@NonNull String provider) {
            // This line shows a dialog asking the user to enable location.
            buildAlertMessageNoGps();
        }
    };

    // This method runs when the activity is created.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // This line calls the parent FragmentActivity setup.
        super.onCreate(savedInstanceState);

        // This line displays the map layout on the screen.
        setContentView(R.layout.activity_maps);

        // This line finds the SupportMapFragment from activity_maps.xml.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        // This line checks that the map fragment was found.
        if (mapFragment != null) {
            // This line asks the fragment to notify this activity when the map is ready.
            mapFragment.getMapAsync(this);
        }
    }

    // This method runs when the Google Map is ready to use.
    @Override
    public void onMapReady(GoogleMap googleMap) {
        // This line saves the GoogleMap object in the activity variable.
        mMap = googleMap;

        // This line shows a short message confirming that the map is ready.
        Toast.makeText(this, "Map Ready", Toast.LENGTH_SHORT).show();

        // This line creates the default Sydney position.
        LatLng sydney = new LatLng(-34, 151);

        // This line adds an initial marker in Sydney.
        mMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));

        // This line moves the camera to Sydney before real location updates arrive.
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 10f));

        // This line checks whether fine location permission is already granted.
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            // This line starts location updates because permission is granted.
            startLocationUpdates();
        } else {
            // This line requests fine location permission from the user.
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    // This method starts reading the user's location from LocationManager.
    private void startLocationUpdates() {
        // This line gets the Android LocationManager system service.
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // This line checks if the GPS provider is enabled.
        boolean isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

        // This line checks if the network provider is enabled.
        boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        // This line checks if both location providers are disabled.
        if (!isGpsEnabled && !isNetworkEnabled) {
            // This line shows a dialog asking the user to enable location.
            buildAlertMessageNoGps();

            // This line stops this method because no provider is enabled.
            return;
        }

        // This line checks fine location permission again before using location features.
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            // This line enables the blue My Location dot on the map.
            mMap.setMyLocationEnabled(true);

            // This line requests location updates from the network provider every 2 seconds.
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000, 0, locationListener);
        }
    }

    // This method builds and shows a dialog when GPS/location is disabled.
    private void buildAlertMessageNoGps() {
        // This line creates the alert dialog builder.
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // This line sets the dialog message.
        builder.setMessage("Your GPS seems to be disabled, do you want to enable it?");

        // This line prevents the dialog from closing when the user taps outside it.
        builder.setCancelable(false);

        // This line adds a Yes button that opens location settings.
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            // This method runs when the user taps Yes.
            @Override
            public void onClick(DialogInterface dialog, int id) {
                // This line opens the Android location settings screen.
                startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            }
        });

        // This line adds a No button that closes the dialog.
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            // This method runs when the user taps No.
            @Override
            public void onClick(DialogInterface dialog, int id) {
                // This line cancels the dialog.
                dialog.cancel();
            }
        });

        // This line shows the dialog on screen.
        builder.show();
    }

    // This method receives the result after the user answers the permission popup.
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        // This line lets the parent class handle its own permission result logic.
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        // This line checks if the result belongs to our location permission request.
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            // This line checks if the user granted the requested permission.
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // This line shows a message when permission is accepted.
                Toast.makeText(this, "Permission accordée", Toast.LENGTH_SHORT).show();

                // This line starts location updates after permission is granted.
                startLocationUpdates();
            } else {
                // This line shows a message when permission is refused.
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
