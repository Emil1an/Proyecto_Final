package com.example.cocina;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MenuActivity extends AppCompatActivity {

    private List<Platillo> listaCompleta = new ArrayList<>();
    private List<Platillo> carrito = new ArrayList<>();
    private Set<String> favoritos = new HashSet<>();
    private RecyclerView recycler;
    private TextView txtTotal;
    private double total = 0.0;
    private String categoriaActual = "Todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Cargar favoritos guardados
        SharedPreferences prefs = getSharedPreferences("CocinaPrefs", MODE_PRIVATE);
        favoritos = new HashSet<>(prefs.getStringSet("favoritos", new HashSet<>()));

        recycler = findViewById(R.id.recyclerMenu);
        txtTotal = findViewById(R.id.txtTotal);
        Button btnVerPedido = findViewById(R.id.btnVerPedido);
        ImageButton btnBack = findViewById(R.id.btnBack);
        
        Button btnTodos = findViewById(R.id.btnTodos);
        Button btnFavoritos = findViewById(R.id.btnFavoritos);
        Button btnDesayunos = findViewById(R.id.btnDesayunos);
        Button btnComidas = findViewById(R.id.btnComidas);
        Button btnCenas = findViewById(R.id.btnCenas);
        Button btnPostres = findViewById(R.id.btnPostres);
        Button btnBebidas = findViewById(R.id.btnBebidas);

        btnBack.setOnClickListener(v -> onBackPressed());

        cargarDatos();

        recycler.setLayoutManager(new LinearLayoutManager(this));
        configurarAdapter(listaCompleta);

        // Filtros
        btnTodos.setOnClickListener(v -> filtrar("Todos"));
        btnFavoritos.setOnClickListener(v -> filtrar("Favoritos"));
        btnDesayunos.setOnClickListener(v -> filtrar("Desayuno"));
        btnComidas.setOnClickListener(v -> filtrar("Comida"));
        btnCenas.setOnClickListener(v -> filtrar("Cena"));
        btnPostres.setOnClickListener(v -> filtrar("Postre"));
        btnBebidas.setOnClickListener(v -> filtrar("Bebida"));

        btnVerPedido.setOnClickListener(v -> mostrarResumenPedido());
    }

    private void configurarAdapter(List<Platillo> lista) {
        recycler.setAdapter(new PlatilloAdapter(lista, platillo -> {
            if (platillo.getCategoria().equals("Bebida")) {
                agregarAlCarrito(platillo, "");
            } else {
                mostrarDialogoIngredientes(platillo);
            }
            return null;
        }, platillo -> {
            toggleFavorito(platillo);
            return null;
        }, favoritos));
    }

    private void toggleFavorito(Platillo p) {
        if (favoritos.contains(p.getNombre())) {
            favoritos.remove(p.getNombre());
            Toast.makeText(this, p.getNombre() + " eliminado de favoritos", Toast.LENGTH_SHORT).show();
        } else {
            favoritos.add(p.getNombre());
            Toast.makeText(this, p.getNombre() + " agregado a favoritos ❤️", Toast.LENGTH_SHORT).show();
        }
        
        // Guardar cambios
        getSharedPreferences("CocinaPrefs", MODE_PRIVATE).edit()
                .putStringSet("favoritos", favoritos).apply();
        
        // Actualizar la vista actual
        filtrar(categoriaActual);
    }

    private void mostrarDialogoIngredientes(Platillo platillo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_ingredientes, null);
        
        TextView titulo = view.findViewById(R.id.txtTituloIngredientes);
        titulo.setText("Personalizar " + platillo.getNombre());
        
        LinearLayout layoutChecks = view.findViewById(R.id.layoutChecksIngredientes);
        List<CheckBox> checkBoxes = new ArrayList<>();

        for (String ingrediente : platillo.getIngredientes()) {
            CheckBox cb = new CheckBox(this);
            cb.setText(ingrediente);
            cb.setChecked(true);
            cb.setTextColor(getResources().getColor(android.R.color.black));
            layoutChecks.addView(cb);
            checkBoxes.add(cb);
        }

        builder.setView(view);
        builder.setPositiveButton("Agregar", (dialog, which) -> {
            StringBuilder seleccionados = new StringBuilder();
            boolean primero = true;
            for (CheckBox cb : checkBoxes) {
                if (cb.isChecked()) {
                    if (!primero) seleccionados.append(", ");
                    seleccionados.append(cb.getText().toString());
                    primero = false;
                }
            }
            String info = seleccionados.length() > 0 ? " (Con: " + seleccionados.toString() + ")" : " (Sin ingredientes)";
            agregarAlCarrito(platillo, info);
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void agregarAlCarrito(Platillo p, String infoExtra) {
        Platillo pConInfo = new Platillo(p.getNombre() + infoExtra, p.getDescripcion(), p.getPrecio(), p.getImagen(), p.getCategoria(), p.getEsRecomendacion(), p.getIngredientes());
        carrito.add(pConInfo);
        total += p.getPrecio();
        txtTotal.setText("Total: $" + total + " (" + carrito.size() + " items)");
        Toast.makeText(this, p.getNombre() + " agregado al pedido", Toast.LENGTH_SHORT).show();
    }

    private void cargarDatos() {
        // --- DESAYUNOS ---
        listaCompleta.add(new Platillo("Chilaquiles Rojos", "Tortillas fritas con salsa roja, crema y queso.", 85.0, R.drawable.chilaquiles, "Desayuno", true, Arrays.asList("Crema", "Queso", "Cebolla", "Huevo")));
        listaCompleta.add(new Platillo("Omelette Especial", "Huevo, jamón, queso y champiñones.", 75.0, R.drawable.omelette, "Desayuno", false, Arrays.asList("Jamón", "Queso", "Champiñones", "Cebolla")));
        
        // --- COMIDAS ---
        listaCompleta.add(new Platillo("Mole Poblano", "Pollo con mole artesanal y arroz.", 145.0, R.drawable.mole_poblano, "Comida", true, Arrays.asList("Ajonjolí", "Cebolla", "Arroz")));
        listaCompleta.add(new Platillo("Enchiladas Suizas", "Pollo, salsa verde cremosa y queso.", 120.0, R.drawable.enchiladas_suizas, "Comida", false, Arrays.asList("Crema", "Queso", "Cebolla", "Cilantro")));
        
        // --- CENAS ---
        listaCompleta.add(new Platillo("Tacos de Arrachera", "Tres tacos con cebollitas y salsa.", 160.0, R.drawable.tacos_arrachera, "Cena", true, Arrays.asList("Cebolla", "Cilantro", "Nopales", "Salsa")));
        listaCompleta.add(new Platillo("Sincronizadas", "Tortillas de harina, jamón y queso fundido.", 65.0, R.drawable.sincronizadas, "Cena", false, Arrays.asList("Pico de gallo", "Salsa", "Crema")));

        // --- POSTRES ---
        listaCompleta.add(new Platillo("Flan Napolitano", "Clásico flan con caramelo.", 55.0, R.drawable.flan, "Postre", false, Arrays.asList("Caramelo", "Cereza")));
        listaCompleta.add(new Platillo("Pastel de Chocolate", "Pastel húmedo con ganache.", 65.0, R.drawable.pastel, "Postre", true, Arrays.asList("Fresa", "Ganache", "Nuez")));
        listaCompleta.add(new Platillo("Cheesecake de Fresa", "Pay de queso sobre base de galleta con mermelada.", 70.0, R.drawable.fresa, "Postre", false, Arrays.asList("Mermelada", "Fruta")));
        listaCompleta.add(new Platillo("Arroz con Leche", "Arroz cocido con leche, canela y pasas.", 45.0, R.drawable.arroz, "Postre", false, Arrays.asList("Canela", "Pasas")));

        // --- BEBIDAS ---
        listaCompleta.add(new Platillo("Agua de Horchata", "Arroz molido con canela y leche.", 35.0, R.drawable.horchata, "Bebida", true, new ArrayList<>()));
        listaCompleta.add(new Platillo("Limonada Natural", "Limón recién exprimido.", 30.0, R.drawable.limonada, "Bebida", false, new ArrayList<>()));
        listaCompleta.add(new Platillo("Café de Olla", "Café con canela y piloncillo.", 40.0, R.drawable.cafe, "Bebida", false, new ArrayList<>()));
        listaCompleta.add(new Platillo("Jugo de Naranja", "100% natural recién exprimido.", 45.0, R.drawable.naranja, "Bebida", false, new ArrayList<>()));
        listaCompleta.add(new Platillo("Malteada de Vainilla", "Helado de vainilla con crema batida.", 60.0, R.drawable.vainilla, "Bebida", false, new ArrayList<>()));
    }

    private void filtrar(String categoria) {
        categoriaActual = categoria;
        if (categoria.equals("Todos")) {
            configurarAdapter(listaCompleta);
        } else if (categoria.equals("Favoritos")) {
            List<Platillo> filtrada = new ArrayList<>();
            for (Platillo p : listaCompleta) {
                if (favoritos.contains(p.getNombre())) {
                    filtrada.add(p);
                }
            }
            configurarAdapter(filtrada);
        } else {
            List<Platillo> filtrada = new ArrayList<>();
            for (Platillo p : listaCompleta) {
                if (p.getCategoria().equals(categoria)) {
                    filtrada.add(p);
                }
            }
            configurarAdapter(filtrada);
        }
    }

    private void guardarEnHistorial(String resumenPedido, String metodoPago) {
        SharedPreferences prefs = getSharedPreferences("PedidosCocina", MODE_PRIVATE);
        String historialActual = prefs.getString("historial", "");
        String direccion = prefs.getString("user_direccion", "Recoger en local");
        
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String nuevoRegistro = "FECHA: " + fecha + "\nENTREGA: " + direccion + "\n" + resumenPedido + 
                             "\nMÉTODO DE PAGO: " + metodoPago +
                             "\n----------------------------\n" + historialActual;
        
        prefs.edit().putString("historial", nuevoRegistro).apply();
    }

    private void mostrarResumenPedido() {
        if (carrito.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Integer> conteo = new HashMap<>();
        Map<String, Double> precios = new HashMap<>();
        
        for (Platillo p : carrito) {
            conteo.put(p.getNombre(), conteo.getOrDefault(p.getNombre(), 0) + 1);
            precios.put(p.getNombre(), p.getPrecio());
        }

        StringBuilder resumen = new StringBuilder();
        for (String nombre : conteo.keySet()) {
            int cantidad = conteo.get(nombre);
            double precioUnitario = precios.get(nombre);
            resumen.append(cantidad).append("x ").append(nombre)
                   .append(" ($").append(precioUnitario * cantidad).append(")\n");
        }
        resumen.append("\nTOTAL FINAL: $").append(total);

        new AlertDialog.Builder(this)
                .setTitle("Tu Pedido a Domicilio")
                .setMessage(resumen.toString())
                .setPositiveButton("Continuar al Pago", (dialog, which) -> {
                    mostrarDialogoPago(resumen.toString());
                })
                .setNegativeButton("Seguir comprando", null)
                .show();
    }

    private void mostrarDialogoPago(String resumenTexto) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_pago, null);
        
        RadioGroup rgMetodo = view.findViewById(R.id.rgMetodoPago);
        LinearLayout layoutEfectivo = view.findViewById(R.id.layoutEfectivo);
        LinearLayout layoutTarjeta = view.findViewById(R.id.layoutTarjeta);
        EditText etBillete = view.findViewById(R.id.etBillete);

        rgMetodo.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbEfectivo) {
                layoutEfectivo.setVisibility(View.VISIBLE);
                layoutTarjeta.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbTarjeta) {
                layoutEfectivo.setVisibility(View.GONE);
                layoutTarjeta.setVisibility(View.VISIBLE);
            }
        });

        builder.setView(view);
        builder.setPositiveButton("Finalizar Pedido", (dialog, which) -> {
            String metodo = "";
            int selectedId = rgMetodo.getCheckedRadioButtonId();
            
            if (selectedId == R.id.rbEfectivo) {
                String billete = etBillete.getText().toString();
                metodo = "Efectivo (Paga con: $" + (billete.isEmpty() ? "Exacto" : billete) + ")";
            } else if (selectedId == R.id.rbTarjeta) {
                metodo = "Tarjeta (Procesada)";
            } else {
                Toast.makeText(this, "Por favor selecciona un método de pago", Toast.LENGTH_SHORT).show();
                return;
            }

            guardarEnHistorial(resumenTexto, metodo);
            Toast.makeText(this, "¡Pedido enviado con éxito!", Toast.LENGTH_LONG).show();
            carrito.clear();
            total = 0.0;
            txtTotal.setText("Total: $0.0 (0 items)");

            // Iniciar seguimiento automático
            Intent intent = new Intent(this, SeguimientoActivity.class);
            intent.putExtra("auto_advance", true);
            startActivity(intent);
        });
        
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }
}