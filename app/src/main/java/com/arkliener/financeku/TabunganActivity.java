package com.arkliener.financeku;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TabunganActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private ListView lvTabungan;
    private FloatingActionButton fabAdd;
    private List<Tabungan> listTabungan = new ArrayList<>();
    private TabunganAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabungan);

        dbHelper = new DatabaseHelper(this);
        lvTabungan = findViewById(R.id.lvTabungan);
        fabAdd = findViewById(R.id.fabAddTabungan);

        adapter = new TabunganAdapter();
        lvTabungan.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showDialogTambah());

        lvTabungan.setOnItemClickListener((parent, view, position, id) -> {
            Tabungan t = listTabungan.get(position);
            showDialogOpsi(t);
        });

        refreshData();
    }

    private void refreshData() {
        listTabungan.clear();
        Cursor cursor = dbHelper.getAllTabungan();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_T_ID));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_T_NAMA));
                int target = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_T_TARGET));
                int terkumpul = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_T_TERKUMPUL));
                listTabungan.add(new Tabungan(id, nama, target, terkumpul));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void showDialogTambah() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_tabungan, null);
        EditText etNama = view.findViewById(R.id.etNamaTabungan);
        EditText etTarget = view.findViewById(R.id.etTargetTabungan);

        new AlertDialog.Builder(this)
                .setTitle("Tambah Target Tabungan")
                .setView(view)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String nama = etNama.getText().toString();
                    String targetStr = etTarget.getText().toString();
                    if (!nama.isEmpty() && !targetStr.isEmpty()) {
                        dbHelper.tambahTabungan(nama, Integer.parseInt(targetStr));
                        refreshData();
                    } else {
                        Toast.makeText(this, "Data tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showDialogOpsi(Tabungan t) {
        String[] options = {"Tambah Saldo", "Hapus"};
        new AlertDialog.Builder(this)
                .setTitle(t.nama)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showDialogTambahSaldo(t);
                    } else {
                        dbHelper.deleteTabungan(t.id);
                        refreshData();
                    }
                })
                .show();
    }

    private void showDialogTambahSaldo(Tabungan t) {
        EditText etSaldo = new EditText(this);
        etSaldo.setHint("Masukkan nominal");
        etSaldo.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        new AlertDialog.Builder(this)
                .setTitle("Tambah Saldo: " + t.nama)
                .setView(etSaldo)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    String saldoStr = etSaldo.getText().toString();
                    if (!saldoStr.isEmpty()) {
                        dbHelper.tambahSaldoTabungan(t.id, Integer.parseInt(saldoStr));
                        refreshData();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private String formatRupiah(int nilai) {
        NumberFormat format = NumberFormat.getInstance(Locale.GERMANY);
        return "Rp " + format.format(nilai);
    }

    private class TabunganAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return listTabungan.size();
        }

        @Override
        public Object getItem(int position) {
            return listTabungan.get(position);
        }

        @Override
        public long getItemId(int position) {
            return listTabungan.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(TabunganActivity.this).inflate(R.layout.item_tabungan, parent, false);
            }
            Tabungan t = listTabungan.get(position);
            TextView tvNama = convertView.findViewById(R.id.tvNamaTabungan);
            TextView tvTerkumpul = convertView.findViewById(R.id.tvTerkumpul);
            TextView tvTarget = convertView.findViewById(R.id.tvTarget);
            ProgressBar pb = convertView.findViewById(R.id.pbTabungan);
            TextView tvPersen = convertView.findViewById(R.id.tvPersentase);

            tvNama.setText(t.nama);
            tvTerkumpul.setText("Terkumpul: " + formatRupiah(t.terkumpul));
            tvTarget.setText("Target: " + formatRupiah(t.target));

            int progress = 0;
            if (t.target > 0) {
                progress = (int) (((double) t.terkumpul / t.target) * 100);
            }
            if (progress > 100) progress = 100;

            pb.setProgress(progress);
            tvPersen.setText(progress + "%");

            return convertView;
        }
    }
}
