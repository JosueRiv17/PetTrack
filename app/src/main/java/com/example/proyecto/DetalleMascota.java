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
    private MascotaDetalle mascotaActual;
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
                Toast.makeText(this, getString(R.string.txtCuenta), Toast.LENGTH_SHORT).show()
        );

        TextView btnVolver = findViewById(R.id.btnVolverDetalle);
        btnVolver.setOnClickListener(v -> finish());

        idMascotaActual = getIntent().getIntExtra("id_mascota", -1);
        if (idMascotaActual == -1) {
            Toast.makeText(this, getString(R.string.txtMsgMascotaNoEncontrada), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DataBaseHelper(this);
        txtConteoVacunas = findViewById(R.id.txtDetalleConteoVacunas);
        contenedorVacunas = findViewById(R.id.contenedorListaVacunasDetalle);

        TextView btnEditarInfo = findViewById(R.id.btnEditarInfoMascota);
        btnEditarInfo.setOnClickListener(v -> mostrarDialogoEditarMascota());

        Button btnAgregarVacuna = findViewById(R.id.btnAgregarVacunaDetalle);
        btnAgregarVacuna.setOnClickListener(v -> mostrarDialogoNuevaVacuna());

        View btnEliminarMascota = findViewById(R.id.btnEliminarMascota);
        if (btnEliminarMascota != null) {
            btnEliminarMascota.setOnClickListener(v -> confirmarEliminarMascota());
        }

        cargarDatosMascota();
    }

    private void cargarDatosMascota() {
        MascotaDetalle mascota = dbHelper.obtenerDetalleMascota(idMascotaActual);
        if (mascota == null) {
            Toast.makeText(this, getString(R.string.txtMsgMascotaNoEncontradaDb), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        mascotaActual = mascota;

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
        txtRaza.setText(!TextUtils.isEmpty(mascota.getRaza())
                ? mascota.getRaza()
                : getString(R.string.txtRazaMestizoDetalle));

        int anioActual = Calendar.getInstance().get(Calendar.YEAR);
        int edad = mascota.getAnoNacimiento() > 0 ? Math.max(0, anioActual - mascota.getAnoNacimiento()) : 0;
        int resAnio = (edad == 1) ? R.string.txtAnioSingular : R.string.txtAnioPlural;
        String edadStr = getString(resAnio, edad);
        if (mascota.getAnoNacimiento() > 0) {
            edadStr += getString(R.string.txtNacidoEn, mascota.getAnoNacimiento());
        }
        txtEdad.setText(getString(R.string.txtPrefijoEdad, edadStr));

        String pesoStr = mascota.getPeso() > 0
                ? getString(R.string.txtPesoKgFormato, mascota.getPeso())
                : getString(R.string.txtPesoNoRegistrado);
        txtPeso.setText(getString(R.string.txtPrefijoPeso, pesoStr));

        String sexoStr = getString(mascota.getSexo() == 1 ? R.string.txtSexoHembra : R.string.txtSexoMacho);
        txtSexo.setText(getString(R.string.txtPrefijoSexo, sexoStr));

        String estStr = getString(mascota.getEsterilizado() == 1 ? R.string.txtSi : R.string.txtNo);
        txtEsterilizado.setText(getString(R.string.txtPrefijoEsterilizado, estStr));

        List<VacunaDetalle> vacunas = mascota.getVacunas();
        int totalVacunas = vacunas.size();
        int resDosis = (totalVacunas == 1) ? R.string.txtDosisSingular : R.string.txtDosisPlural;
        txtConteoVacunas.setText(getString(resDosis, totalVacunas));

        contenedorVacunas.removeAllViews();
        mostrarListaVacunas(contenedorVacunas, vacunas);
    }

    private void mostrarDialogoEditarMascota() {
        if (mascotaActual == null) return;

        ScrollView scrollModal = new ScrollView(this);
        scrollModal.setBackgroundColor(Color.parseColor("#FAF8F5"));

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        contenedor.setPadding(pad, pad, pad, pad);
        scrollModal.addView(contenedor);

        String pesoInicial = mascotaActual.getPeso() > 0
                ? String.valueOf(mascotaActual.getPeso())
                : "";

        EditText etPeso = crearCampoModal(
                contenedor,
                getString(R.string.txtLblPesoKg),
                getString(R.string.txtHintPesoKg),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL,
                pesoInicial
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.txtTituloEditarMascota))
                .setView(scrollModal)
                .setPositiveButton(getString(R.string.btnGuardarCambios), null)
                .setNegativeButton(getString(R.string.btnCancelarModal), null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnGuardar = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnGuardar.setOnClickListener(v -> {
                String pesoStr = etPeso.getText().toString().trim();

                double peso = 0.0;
                if (!TextUtils.isEmpty(pesoStr)) {
                    try {
                        peso = Double.parseDouble(pesoStr);
                        if (peso < 0) {
                            etPeso.setError(getString(R.string.txtErrPesoNoValido));
                            etPeso.requestFocus();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        etPeso.setError(getString(R.string.txtErrPesoNoValido));
                        etPeso.requestFocus();
                        return;
                    }
                }

                int anioActual = Calendar.getInstance().get(Calendar.YEAR);
                int edadAnios = mascotaActual.getAnoNacimiento() > 0
                        ? Math.max(0, anioActual - mascotaActual.getAnoNacimiento())
                        : 0;

                String razaActual = !TextUtils.isEmpty(mascotaActual.getRaza())
                        ? mascotaActual.getRaza()
                        : getString(R.string.txtRazaMestizoDetalle);

                boolean ok = dbHelper.actualizarMascota(
                        idMascotaActual,
                        mascotaActual.getNombre(),
                        razaActual,
                        edadAnios,
                        peso,
                        mascotaActual.getEsterilizado(),
                        mascotaActual.getSexo(),
                        mascotaActual.getFoto()
                );

                if (ok) {
                    Toast.makeText(this, getString(R.string.txtMsgMascotaActualizada), Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    cargarDatosMascota();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, getString(R.string.txtMsgErrorActualizarMascota), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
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
                contenedor,
                getString(R.string.txtLblNombreVacuna),
                getString(R.string.txtHintNombreVacuna),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS,
                ""
        );
        EditText etFolioLote = crearCampoModal(
                contenedor,
                getString(R.string.txtLblFolioLote),
                getString(R.string.txtHintFolioLote),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS,
                ""
        );
        EditText etNumRegistro = crearCampoModal(
                contenedor,
                getString(R.string.txtLblNumRegistro),
                getString(R.string.txtHintNumRegistro),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS,
                ""
        );
        EditText etFechaAplicacion = crearCampoModal(
                contenedor,
                getString(R.string.txtLblFechaAplicacion),
                getString(R.string.txtHintFechaAplicacion),
                InputType.TYPE_CLASS_DATETIME,
                hoy
        );
        EditText etProximaAplicacion = crearCampoModal(
                contenedor,
                getString(R.string.txtLblProximaAplicacion),
                getString(R.string.txtHintProximaAplicacion),
                InputType.TYPE_CLASS_DATETIME,
                ""
        );
        EditText etDescripcion = crearCampoModal(
                contenedor,
                getString(R.string.txtLblDescripcionVacuna),
                getString(R.string.txtHintDescripcionVacuna),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                ""
        );

        configurarSelectorFecha(etFechaAplicacion, true);
        configurarSelectorFecha(etProximaAplicacion, false);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.txtTituloDialogoVacuna))
                .setView(scrollModal)
                .setPositiveButton(getString(R.string.btnGuardarVacunaModal), null)
                .setNegativeButton(getString(R.string.btnCancelarModal), null)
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
                    etNombreVacuna.setError(getString(R.string.txtErrCampoObligatorio));
                    etNombreVacuna.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(folio)) {
                    etFolioLote.setError(getString(R.string.txtErrCampoObligatorio));
                    etFolioLote.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(numReg)) {
                    etNumRegistro.setError(getString(R.string.txtErrCampoObligatorio));
                    etNumRegistro.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(fechaAp)) {
                    fechaAp = hoy;
                }

                VacunaPendiente nueva = new VacunaPendiente(
                        nombreVac, folio, numReg, desc, fechaAp, proxAp
                );

                if (dbHelper.agregarVacunaAMascota(idMascotaActual, nueva)) {
                    Toast.makeText(this, getString(R.string.txtMsgVacunaAgregada), Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    cargarDatosMascota();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, getString(R.string.txtMsgErrorGuardarVacuna), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void mostrarDialogoEditarVacuna(VacunaDetalle vacuna) {
        if (vacuna == null) return;

        ScrollView scrollModal = new ScrollView(this);
        scrollModal.setBackgroundColor(Color.parseColor("#FAF8F5"));

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        contenedor.setPadding(pad, pad, pad, pad);
        scrollModal.addView(contenedor);

        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        EditText etNombreVacuna = crearCampoModal(
                contenedor,
                getString(R.string.txtLblNombreVacuna),
                getString(R.string.txtHintNombreVacuna),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS,
                vacuna.getNombre()
        );
        EditText etFolioLote = crearCampoModal(
                contenedor,
                getString(R.string.txtLblFolioLote),
                getString(R.string.txtHintFolioLote),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS,
                vacuna.getFolioLote()
        );
        EditText etNumRegistro = crearCampoModal(
                contenedor,
                getString(R.string.txtLblNumRegistro),
                getString(R.string.txtHintNumRegistro),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS,
                vacuna.getNumeroRegistro()
        );
        EditText etFechaAplicacion = crearCampoModal(
                contenedor,
                getString(R.string.txtLblFechaAplicacion),
                getString(R.string.txtHintFechaAplicacion),
                InputType.TYPE_CLASS_DATETIME,
                vacuna.getFechaAplicacion()
        );
        EditText etProximaAplicacion = crearCampoModal(
                contenedor,
                getString(R.string.txtLblProximaAplicacion),
                getString(R.string.txtHintProximaAplicacion),
                InputType.TYPE_CLASS_DATETIME,
                vacuna.getProximaAplicacion() != null ? vacuna.getProximaAplicacion() : ""
        );
        EditText etDescripcion = crearCampoModal(
                contenedor,
                getString(R.string.txtLblDescripcionVacuna),
                getString(R.string.txtHintDescripcionVacuna),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                vacuna.getDescripcion() != null ? vacuna.getDescripcion() : ""
        );

        configurarSelectorFecha(etFechaAplicacion, true);
        configurarSelectorFecha(etProximaAplicacion, false);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.txtTituloEditarVacuna))
                .setView(scrollModal)
                .setPositiveButton(getString(R.string.btnGuardarCambios), null)
                .setNegativeButton(getString(R.string.btnCancelarModal), null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnGuardar = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnGuardar.setOnClickListener(v -> {
                String nombreVac = etNombreVacuna.getText().toString().trim();
                String folio = etFolioLote.getText().toString().trim();
                String numReg = etNumRegistro.getText().toString().trim();
                String fechaAp = etFechaAplicacion.getText().toString().trim();
                String proxAp = etProximaAplicacion.getText().toString().trim();
                String desc = etDescripcion.getText().toString().trim();

                if (TextUtils.isEmpty(nombreVac)) {
                    etNombreVacuna.setError(getString(R.string.txtErrCampoObligatorio));
                    etNombreVacuna.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(folio)) {
                    etFolioLote.setError(getString(R.string.txtErrCampoObligatorio));
                    etFolioLote.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(numReg)) {
                    etNumRegistro.setError(getString(R.string.txtErrCampoObligatorio));
                    etNumRegistro.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(fechaAp)) {
                    fechaAp = hoy;
                }

                boolean ok = dbHelper.actualizarVacunaDeMascota(
                        idMascotaActual,
                        vacuna.getNombre(),
                        vacuna.getFolioLote(),
                        vacuna.getNumeroRegistro(),
                        nombreVac,
                        folio,
                        numReg,
                        desc,
                        fechaAp,
                        proxAp
                );

                if (ok) {
                    Toast.makeText(this, getString(R.string.txtMsgVacunaActualizada), Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    cargarDatosMascota();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, getString(R.string.txtMsgErrorActualizarVacuna), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void confirmarEliminarVacuna(VacunaDetalle vacuna) {
        if (vacuna == null) return;

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.txtTituloConfirmarEliminarVacuna))
                .setMessage(getString(R.string.txtMsgConfirmarEliminarVacuna))
                .setPositiveButton(getString(R.string.btnConfirmarEliminar), (dialog, which) -> {
                    boolean ok = dbHelper.eliminarVacunaDeMascota(
                            idMascotaActual,
                            vacuna.getNombre(),
                            vacuna.getFolioLote(),
                            vacuna.getNumeroRegistro()
                    );
                    if (ok) {
                        Toast.makeText(this, getString(R.string.txtMsgVacunaEliminada), Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        cargarDatosMascota();
                    } else {
                        Toast.makeText(this, getString(R.string.txtMsgErrorEliminarVacuna), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(getString(R.string.btnCancelarModal), null)
                .show();
    }

    private void confirmarEliminarMascota() {
        if (mascotaActual == null) return;

        String nombreMascota = !TextUtils.isEmpty(mascotaActual.getNombre())
                ? mascotaActual.getNombre()
                : getString(R.string.txtNombreDetallePlaceholder);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.txtTituloConfirmarEliminarMascota))
                .setMessage(getString(R.string.txtMsgConfirmarEliminarMascota, nombreMascota))
                .setPositiveButton(getString(R.string.btnConfirmarEliminar), (dialog, which) -> {
                    if (dbHelper.eliminarMascotaPorId(idMascotaActual)) {
                        Toast.makeText(this, getString(R.string.txtMsgMascotaEliminada), Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, getString(R.string.txtMsgErrorEliminarMascota), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(getString(R.string.btnCancelarModal), null)
                .show();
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
            tvVacio.setText(getString(R.string.txtSinVacunasRegistradas));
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
            StringBuilder sbFechas = new StringBuilder(getString(R.string.txtFechaAplicada, v.getFechaAplicacion()));
            if (!TextUtils.isEmpty(v.getProximaAplicacion())) {
                sbFechas.append(getString(R.string.txtProximaAplicada, v.getProximaAplicacion()));
            }
            tvFechas.setText(sbFechas.toString());
            tvFechas.setTextColor(Color.parseColor("#355847"));
            tvFechas.setTextSize(13f);
            tvFechas.setPadding(0, (int) (6 * density), 0, 0);
            card.addView(tvFechas);

            TextView tvLote = new TextView(this);
            String loteStr = getString(R.string.txtLoteYRegistro, v.getFolioLote(), v.getNumeroRegistro());
            tvLote.setText(loteStr);
            tvLote.setTextColor(Color.parseColor("#55615A"));
            tvLote.setTextSize(12f);
            tvLote.setPadding(0, (int) (4 * density), 0, 0);
            card.addView(tvLote);

            if (!TextUtils.isEmpty(v.getDescripcion())) {
                TextView tvDesc = new TextView(this);
                tvDesc.setText(getString(R.string.txtNotasVacuna, v.getDescripcion()));
                tvDesc.setTextColor(Color.parseColor("#6E7772"));
                tvDesc.setTextSize(12f);
                tvDesc.setPadding(0, (int) (4 * density), 0, 0);
                card.addView(tvDesc);
            }

            LinearLayout filaAcciones = new LinearLayout(this);
            filaAcciones.setOrientation(LinearLayout.HORIZONTAL);
            filaAcciones.setPadding(0, (int) (8 * density), 0, 0);

            TextView btnEditarVacuna = new TextView(this);
            btnEditarVacuna.setText(getString(R.string.btnEditarVacuna));
            btnEditarVacuna.setTextColor(Color.parseColor("#2F5D46"));
            btnEditarVacuna.setTextSize(12f);
            btnEditarVacuna.setTypeface(null, Typeface.BOLD);
            btnEditarVacuna.setPadding(0, 0, (int) (18 * density), 0);
            btnEditarVacuna.setOnClickListener(view -> mostrarDialogoEditarVacuna(v));
            filaAcciones.addView(btnEditarVacuna);

            TextView btnEliminarVacuna = new TextView(this);
            btnEliminarVacuna.setText(getString(R.string.btnEliminarVacuna));
            btnEliminarVacuna.setTextColor(Color.parseColor("#B3261E"));
            btnEliminarVacuna.setTextSize(12f);
            btnEliminarVacuna.setTypeface(null, Typeface.BOLD);
            btnEliminarVacuna.setOnClickListener(view -> confirmarEliminarVacuna(v));
            filaAcciones.addView(btnEliminarVacuna);

            card.addView(filaAcciones);

            contenedor.addView(card, params);
        }
    }
}