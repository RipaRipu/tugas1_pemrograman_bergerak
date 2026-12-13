package com.example.joycafe;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Helper class untuk menghitung total harga pesanan di Joy Cafe.
 * Dipisahkan dari Activity agar mudah diuji dengan JUnit local unit test.
 */
public class OrderCalculator {

    public static final int PRICE_EXTRA_SHOT = 5000;
    public static final int PRICE_OAT_MILK = 7000;
    public static final int PRICE_WHIPPED_CREAM = 4000;
    public static final int FEE_DELIVERY = 5000;

    /**
     * Menghitung total harga pesanan berdasarkan harga dasar, jumlah, topping, dan pengiriman.
     */
    public int calculateTotal(int basePrice, int quantity, boolean extraShot,
                              boolean oatMilk, boolean whippedCream, boolean isDelivery) {
        if (basePrice < 0 || quantity <= 0) {
            throw new IllegalArgumentException("Harga dan jumlah pesanan harus valid.");
        }

        int toppingPerItem = 0;
        if (extraShot) {
            toppingPerItem += PRICE_EXTRA_SHOT;
        }
        if (oatMilk) {
            toppingPerItem += PRICE_OAT_MILK;
        }
        if (whippedCream) {
            toppingPerItem += PRICE_WHIPPED_CREAM;
        }

        int subtotal = (basePrice + toppingPerItem) * quantity;
        int deliveryFee = isDelivery ? FEE_DELIVERY : 0;
        return subtotal + deliveryFee;
    }

    /**
     * Memformat angka menjadi string mata uang Rupiah (contoh: Rp 25.000).
     */
    public static String formatRupiah(int amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + formatter.format(amount);
    }
}
