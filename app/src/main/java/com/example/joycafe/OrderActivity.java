package com.example.joycafe;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class OrderActivity extends AppCompatActivity {

    private static final String TAG = OrderActivity.class.getSimpleName();
    private static final String STATE_ITEM_NAME = "state_item_name";
    private static final String STATE_ITEM_PRICE = "state_item_price";

    private String mItemName;
    private int mBasePrice;
    private int mQuantity = 1;
    private String mDeliveryMethod;

    private final OrderCalculator mCalculator = new OrderCalculator();

    private TextView mTvOrderItem;
    private TextView mTvTotalPrice;
    private EditText mEtCustomerName;
    private EditText mEtPhone;
    private Spinner mSpinnerQuantity;
    private RadioGroup mRgDelivery;
    private CheckBox mCbExtraShot;
    private CheckBox mCbOatMilk;
    private CheckBox mCbWhippedCream;
    private SwitchCompat mSwitchLessSugar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        initViews();
        restoreOrderData(savedInstanceState);
        setupSpinner();
        updateTotalDisplay();
    }

    private void initViews() {
        mTvOrderItem = findViewById(R.id.tv_order_item);
        mTvTotalPrice = findViewById(R.id.tv_total_price);
        mEtCustomerName = findViewById(R.id.et_customer_name);
        mEtPhone = findViewById(R.id.et_phone);
        mSpinnerQuantity = findViewById(R.id.spinner_quantity);
        mRgDelivery = findViewById(R.id.rg_delivery);
        mCbExtraShot = findViewById(R.id.cb_extra_shot);
        mCbOatMilk = findViewById(R.id.cb_oat_milk);
        mCbWhippedCream = findViewById(R.id.cb_whipped_cream);
        mSwitchLessSugar = findViewById(R.id.switch_less_sugar);

        mDeliveryMethod = getString(R.string.method_dine_in);
    }

    private void restoreOrderData(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            mItemName = savedInstanceState.getString(STATE_ITEM_NAME, getString(R.string.menu_espresso_name));
            mBasePrice = savedInstanceState.getInt(STATE_ITEM_PRICE, 25000);
        } else {
            Intent intent = getIntent();
            mItemName = intent.getStringExtra(MainActivity.EXTRA_ITEM_NAME);
            mBasePrice = intent.getIntExtra(MainActivity.EXTRA_ITEM_PRICE, 25000);
            if (mItemName == null || mItemName.isEmpty()) {
                mItemName = getString(R.string.menu_espresso_name);
            }
        }
        mTvOrderItem.setText(mItemName + " (" + OrderCalculator.formatRupiah(mBasePrice) + ")");
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.quantity_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mSpinnerQuantity.setAdapter(adapter);
        mSpinnerQuantity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                mQuantity = Integer.parseInt(parent.getItemAtPosition(position).toString());
                updateTotalDisplay();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                mQuantity = 1;
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ITEM_NAME, mItemName);
        outState.putInt(STATE_ITEM_PRICE, mBasePrice);
    }

    public void onDeliveryOptionClicked(View view) {
        boolean checked = ((RadioButton) view).isChecked();
        if (!checked) {
            return;
        }
        int id = view.getId();
        if (id == R.id.rb_dine_in) {
            mDeliveryMethod = getString(R.string.method_dine_in);
        } else if (id == R.id.rb_take_away) {
            mDeliveryMethod = getString(R.string.method_take_away);
        } else if (id == R.id.rb_delivery) {
            mDeliveryMethod = getString(R.string.method_delivery);
        }
        updateTotalDisplay();
    }

    public void onToppingClicked(View view) {
        updateTotalDisplay();
    }

    private int getCurrentTotal() {
        boolean isDelivery = mRgDelivery.getCheckedRadioButtonId() == R.id.rb_delivery;
        return mCalculator.calculateTotal(
                mBasePrice,
                mQuantity,
                mCbExtraShot.isChecked(),
                mCbOatMilk.isChecked(),
                mCbWhippedCream.isChecked(),
                isDelivery
        );
    }

    private void updateTotalDisplay() {
        int total = getCurrentTotal();
        mTvTotalPrice.setText(getString(R.string.total_prefix) + " " + OrderCalculator.formatRupiah(total));
    }

    public void onSubmitOrderClick(View view) {
        String customerName = mEtCustomerName.getText().toString().trim();
        if (customerName.isEmpty()) {
            mEtCustomerName.setError(getString(R.string.error_empty_name));
            mEtCustomerName.requestFocus();
            return;
        }

        String phone = mEtPhone.getText().toString().trim();
        String sugarNote = mSwitchLessSugar.isChecked() ? "Less Sugar" : "Normal Sugar";
        int total = getCurrentTotal();

        StringBuilder summary = new StringBuilder();
        summary.append("Pemesan: ").append(customerName).append("\n");
        if (!phone.isEmpty()) {
            summary.append("No. HP: ").append(phone).append("\n");
        }
        summary.append("Menu: ").append(mItemName).append(" x").append(mQuantity).append("\n");
        summary.append("Metode: ").append(mDeliveryMethod).append("\n");
        summary.append("Gula: ").append(sugarNote).append("\n");
        summary.append("Total Bayar: ").append(OrderCalculator.formatRupiah(total));

        Log.d(TAG, "Konfirmasi pesanan:\n" + summary);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_confirm_title)
                .setMessage(summary.toString())
                .setPositiveButton(R.string.dialog_ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(OrderActivity.this,
                                R.string.order_success_toast,
                                Toast.LENGTH_LONG).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
