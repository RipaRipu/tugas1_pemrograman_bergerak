package com.example.joycafe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = MainActivity.class.getSimpleName();

    public static final String EXTRA_ITEM_NAME = "com.example.joycafe.extra.ITEM_NAME";
    public static final String EXTRA_ITEM_PRICE = "com.example.joycafe.extra.ITEM_PRICE";

    private static final int PRICE_ESPRESSO = 25000;
    private static final int PRICE_MATCHA = 28000;
    private static final int PRICE_CROISSANT = 22000;

    private String mSelectedMenuName;
    private int mSelectedMenuPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mSelectedMenuName = getString(R.string.menu_espresso_name);
        mSelectedMenuPrice = PRICE_ESPRESSO;

        FloatingActionButton fab = findViewById(R.id.fab_order);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "FAB diklik, membuka OrderActivity untuk: " + mSelectedMenuName);
                openOrderActivity(mSelectedMenuName, mSelectedMenuPrice);
            }
        });
    }

    public void onEspressoClick(View view) {
        selectAndOrder(getString(R.string.menu_espresso_name), PRICE_ESPRESSO);
    }

    public void onMatchaClick(View view) {
        selectAndOrder(getString(R.string.menu_matcha_name), PRICE_MATCHA);
    }

    public void onCroissantClick(View view) {
        selectAndOrder(getString(R.string.menu_croissant_name), PRICE_CROISSANT);
    }

    private void selectAndOrder(String itemName, int itemPrice) {
        mSelectedMenuName = itemName;
        mSelectedMenuPrice = itemPrice;
        Toast.makeText(this, "Anda memilih " + itemName, Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Menu dipilih: " + itemName + " (" + itemPrice + ")");
        openOrderActivity(itemName, itemPrice);
    }

    private void openOrderActivity(String itemName, int itemPrice) {
        Intent intent = new Intent(this, OrderActivity.class);
        intent.putExtra(EXTRA_ITEM_NAME, itemName);
        intent.putExtra(EXTRA_ITEM_PRICE, itemPrice);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_call_cashier) {
            dialCashier();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void dialCashier() {
        Intent dialIntent = new Intent(Intent.ACTION_DIAL);
        dialIntent.setData(Uri.parse("tel:0214210894"));
        if (dialIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(dialIntent);
        } else {
            Toast.makeText(this, "Aplikasi telepon tidak tersedia.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
