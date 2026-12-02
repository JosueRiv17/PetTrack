package com.example.proyecto;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DetalleMascota extends AppCompatActivity {

    private int idMascotaActual = -1;
    private DataBaseHelper dbHelper;
    private TextView txtConteoVacunas;
    private LinearLayout contenedorVacunas;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detalle_mascota);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainDetalle), (View v, WindowInsetsCompat insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int idUsuarioActual = getIntent().getIntExtra("id_usuario", 1);

        LinearLayout btnNavInicio = findViewById(R.id.btnNavInicioDetalle);
        LinearLayout btnNavAgregar = findViewById(R.id.btnNavAgregarDetalle);
        LinearLayout btnNavCuenta = findViewById(R.id.btnNavCuentaDetalle);

        btnNavInicio.setOnClickListener(v -> finish());

        btnNavAgregar.setOnClickListener(v -> {
            Intent intentAgregar = new Intent(DetalleMascota.this, AgregarMascota.class);
            intentAgregar.putExtra("id_usuario", idUsuarioActual);
            startActivity(intentAgregar);
            finish();
        });

        btnNavCuenta.setOnClickListener(v ->
                Toast.makeText(this, "Cuenta", Toast.LENGTH_SHORT).show()
        );

        TextView btnVolver = findViewById(R.id.btnVolverDetalle);
        btnVolver.setOnClickListener(v -> finish());

        idMascotaActual = getIntent().getIntExtra("id_mascota", -1);
        if (idMascotaActual == -1) {
            Toast.makeText(this, "No se encontró la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DataBaseHelper(this);
        txtConteoVacunas = findViewById(R.id.txtDetalleConteoVacunas);
        contenedorVacunas = findViewById(R.id.contenedorListaVacunasDetalle);

        Button btnAgregarVacuna = findViewById(R.id.btnAgregarVacunaDetalle);
        btnAgregarVacuna.setOnClickListener(v -> mostrarDialogoNuevaVacuna());

        cargarDatosMascota();
    }

    private void cargarDatosMascota() {
        MascotaDetalle mascota = dbHelper.obtenerDetalleMascota(idMascotaActual);
        if (mascota == null) {
            Toast.makeText(this, "Mascota no encontrada en la base de datos", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView ivFoto = findViewById(R.id.ivDetalleFoto);
        TextView txtNombre = findViewById(R.id.txtDetalleNombre);
        TextView txtRaza = findViewById(R.id.txtDetalleRaza);
        TextView txtEdad = findViewById(R.id.txtDetalleEdad);
        TextView txtPeso = findViewById(R.id.txtDetallePeso);
        TextView txtSexo = findViewById(R.id.txtDetalleSexo);
        TextView txtEsterilizado = findViewById(R.id.txtDetalleEsterilizado);

        if (!TextUtils.isEmpty(mascota.getFoto())) {
            try {
                ivFoto.setImageURI(Uri.parse(mascota.getFoto()));
            } catch (Exception e) {
                ivFoto.setImageResource(R.drawable.icon_usuario);
            }
        } else {
            ivFoto.setImageResource(R.drawable.icon_usuario);
        }

        txtNombre.setText(mascota.getNombre());
        txtRaza.setText(!TextUtils.isEmpty(mascota.getRaza()) ? mascota.getRaza() : "Mestizo");

        int anioActual = Calendar.getInstance().get(Calendar.YEAR);
        int edad = mascota.getAnoNacimiento() > 0 ? Math.max(0, anioActual - mascota.getAnoNacimiento()) : 0;
        String edadStr = edad + (edad == 1 ? " año" : " años");
        if (mascota.getAnoNacimiento() > 0) {
            edadStr += " (Nacido en " + mascota.getAnoNacimiento() + ")";
        }
        txtEdad.setText("Edad: " + edadStr);

        String pesoStr = mascota.getPeso() > 0
                ? String.format(Locale.getDefault(), "%.1f kg", mascota.getPeso())
                : "No registrado";
        txtPeso.setText("Peso: " + pesoStr);

        txtSexo.setText("Sexo: " + (mascota.getSexo() == 1 ? "Hembra" : "Macho"));
        txtEsterilizado.setText("Esterilizado/a: " + (mascota.getEsterilizado() == 1 ? "Sí" : "No"));

        List<VacunaDetalle> vacunas = mascota.getVacunas();
        int totalVacunas = vacunas.size();
        txtConteoVacunas.setText(totalVacunas + (totalVacunas == 1 ? " dosis" : " dosis"));

        contenedorVacunas.removeAllViews();
        mostrarListaVacunas(contenedorVacunas, vacunas);
    }

    private void mostrarDialogoNuevaVacuna() {
        ScrollView scrollModal = new ScrollView(this);
        scrollModal.setBackgroundColor(Color.parseColor("#FAF8F5"));

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        contenedor.setPadding(pad, pad, pad, pad);
        scrollModal.addView(contenedor);

        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        EditText etNombreVacuna = crearCampoModal(
                contenedor, "Nombre de la vacuna *", "Ej. Rabia, Séxtuple",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, ""
        );
        EditText etFolioLote = crearCampoModal(
                contenedor, "Folio / Lote *", "Ej. LOT-2026-A1",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, ""
        );
        EditText etNumRegistro = crearCampoModal(
                contenedor, "Número de registro *", "Ej. SAGARPA-1234",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, ""
        );
        EditText etFechaAplicacion = crearCampoModal(
                contenedor, "Fecha de aplicación * (toca para elegir)", "AAAA-MM-DD",
                InputType.TYPE_CLASS_DATETIME, hoy
        );
        EditText etProximaAplicacion = crearCampoModal(
                contenedor, "Próxima aplicación (toca para elegir)", "AAAA-MM-DD (opcional)",
                InputType.TYPE_CLASS_DATETIME, ""
        );
        EditText etDescripcion = crearCampoModal(
                contenedor, "Descripción", "Notas o refuerzo (opcional)",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, ""
        );

        configurarSelectorFecha(etFechaAplicacion, true);
        configurarSelectorFecha(etProximaAplicacion, false);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Agregar vacuna")
                .setView(scrollModal)
                .setPositiveButton("Guardar vacuna", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnPositivo = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnPositivo.setOnClickListener(v -> {
                String nombreVac = etNombreVacuna.getText().toString().trim();
                String folio = etFolioLote.getText().toString().trim();
                String numReg = etNumRegistro.getText().toString().trim();
                String fechaAp = etFechaAplicacion.getText().toString().trim();
                String proxAp = etProximaAplicacion.getText().toString().trim();
                String desc = etDescripcion.getText().toString().trim();

                if (TextUtils.isEmpty(nombreVac)) {
                    etNombreVacuna.setError("Campo obligatorio");
                    etNombreVacuna.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(folio)) {
                    etFolioLote.setError("Campo obligatorio");
                    etFolioLote.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(numReg)) {
                    etNumRegistro.setError("Campo obligatorio");
                    etNumRegistro.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(fechaAp)) {
                    fechaAp = hoy;
                }

                VacunaPendiente nueva = new VacunaPendiente(
                        nombreVac,folio, numReg, desc, fechaAp, proxAp
                );

                if (dbHelper.agregarVacunaAMascota(idMascotaActual, nueva)) {
                    Toast.makeText(this, "Vacuna agregada", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    cargarDatosMascota();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Error al guardar la vacuna", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void configurarSelectorFecha(EditText campoFecha, boolean esFechaAplicacion) {
        campoFecha.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            String actual = campoFecha.getText().toString().trim();
            if (!actual.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date parsed = sdf.parse(actual);
                    if (parsed != null) {
                        cal.setTime(parsed);
                    }
                } catch (Exception ignored) {
                }
            }

            int anio = cal.get(Calendar.YEAR);
            int mes = cal.get(Calendar.MONTH);
            int dia = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog picker = new DatePickerDialog(
                    this,
                    (view, y, m, d) -> {
                        String fechaFormateada = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d);
                        campoFecha.setText(fechaFormateada);
                        campoFecha.setError(null);
                    },
                    anio, mes, dia
            );

            if (esFechaAplicacion) {
                picker.getDatePicker().setMaxDate(System.currentTimeMillis());
            }

            picker.show();
        });
    }

    private EditText crearCampoModal(LinearLayout contenedor, String etiqueta, String hint,
                                     int inputType, String valorInicial) {
        float density = getResources().getDisplayMetrics().density;

        TextView tv = new TextView(this);
        tv.setText(etiqueta);
        tv.setTextColor(Color.parseColor("#2F3E38"));
        tv.setTextSize(12f);
        tv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        tvParams.topMargin = (int) (10 * density);
        contenedor.addView(tv, tvParams);

        EditText et = new EditText(this);
        et.setHint(hint);
        et.setText(valorInicial);
        et.setInputType(inputType);
        et.setTextColor(Color.parseColor("#1F2421"));
        et.setHintTextColor(Color.parseColor("#9AA39E"));
        et.setBackgroundColor(Color.WHITE);
        int hPad = (int) (12 * density);
        int vPad = (int) (10 * density);
        et.setPadding(hPad, vPad, hPad, vPad);
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        etParams.topMargin = (int) (4 * density);
        contenedor.addView(et, etParams);
        return et;
    }

    private void mostrarListaVacunas(LinearLayout contenedor, List<VacunaDetalle> vacunas) {
        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (16 * density);

        if (vacunas.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("Aún no hay vacunas registradas para esta mascota.");
            tvVacio.setTextColor(Color.parseColor("#6E7772"));
            tvVacio.setBackgroundColor(Color.WHITE);
            tvVacio.setPadding(pad, pad, pad, pad);
            contenedor.addView(tvVacio);
            return;
        }

        for (int i = 0; i < vacunas.size(); i++) {
            VacunaDetalle v = vacunas.get(i);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(i % 2 == 0 ? Color.WHITE : Color.parseColor("#EFF4EE"));
            card.setPadding(pad, pad, pad, pad);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = (int) (12 * density);

            TextView tvTitulo = new TextView(this);
            tvTitulo.setText(v.getNombre());
            tvTitulo.setTextColor(Color.parseColor("#1F2421"));
            tvTitulo.setTextSize(16f);
            tvTitulo.setTypeface(null, Typeface.BOLD);
            card.addView(tvTitulo);

            TextView tvFechas = new TextView(this);
            StringBuilder sbFechas = new StringBuilder("Aplicada: ").append(v.getFechaAplicacion());
            if (!TextUtils.isEmpty(v.getProximaAplicacion())) {
                sbFechas.append("  ·  Próxima: ").append(v.getProximaAplicacion());
            }
            tvFechas.setText(sbFechas.toString());
            tvFechas.setTextColor(Color.parseColor("#355847"));
            tvFechas.setTextSize(13f);
            tvFechas.setPadding(0, (int) (6 * density), 0, 0);
            card.addView(tvFechas);

            TextView tvLote = new TextView(this);
            StringBuilder sbLote = new StringBuilder("Lote: ").append(v.getFolioLote())
                    .append("  ·  Registro: ").append(v.getNumeroRegistro());

            tvLote.setText(sbLote.toString());
            tvLote.setTextColor(Color.parseColor("#55615A"));
            tvLote.setTextSize(12f);
            tvLote.setPadding(0, (int) (4 * density), 0, 0);
            card.addView(tvLote);

            if (!TextUtils.isEmpty(v.getDescripcion())) {
                TextView tvDesc = new TextView(this);
                tvDesc.setText("Notas: " + v.getDescripcion());
                tvDesc.setTextColor(Color.parseColor("#6E7772"));
                tvDesc.setTextSize(12f);
                tvDesc.setPadding(0, (int) (4 * density), 0, 0);
                card.addView(tvDesc);
            }

            contenedor.addView(card, params);
        }
    }
}