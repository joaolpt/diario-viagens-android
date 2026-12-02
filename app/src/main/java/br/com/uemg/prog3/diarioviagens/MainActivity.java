package br.com.uemg.prog3.diarioviagens;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

import br.com.uemg.prog3.diarioviagens.dao.ViagemDAO;
import br.com.uemg.prog3.diarioviagens.model.Viagem;

public class MainActivity extends AppCompatActivity {

    private ListView listViagens;
    private TextView txtListaVazia;
    private Button btnNovaViagem;

    private ViagemDAO viagemDAO;
    private List<Viagem> listaViagens;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listViagens = findViewById(R.id.listViagens);
        txtListaVazia = findViewById(R.id.txtListaVazia);
        btnNovaViagem = findViewById(R.id.btnNovaViagem);

        viagemDAO = new ViagemDAO(this);

        // Botão para cadastrar nova viagem
        btnNovaViagem.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroViagemActivity.class);
            startActivity(intent);
        });

        // Clique curto: abrir viagem para visualizar/editar
        listViagens.setOnItemClickListener((parent, view, position, id) -> {
            Viagem viagemSelecionada = listaViagens.get(position);
            Intent intent = new Intent(MainActivity.this, CadastroViagemActivity.class);
            intent.putExtra("viagem", viagemSelecionada);
            startActivity(intent);
        });

        // Clique longo: confirmar exclusão no SQLite
        listViagens.setOnItemLongClickListener((parent, view, position, id) -> {
            Viagem viagemSelecionada = listaViagens.get(position);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Excluir Viagem")
                    .setMessage("Deseja excluir \"" + viagemSelecionada.getTitulo() + "\"?")
                    .setPositiveButton("Excluir", (dialog, which) -> {
                        viagemDAO.excluir(viagemSelecionada.getId());
                        Toast.makeText(MainActivity.this, "Viagem excluída!", Toast.LENGTH_SHORT).show();
                        carregarLista();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarLista();
    }

    private void carregarLista() {
        listaViagens = viagemDAO.listarTodos();

        if (listaViagens.isEmpty()) {
            txtListaVazia.setVisibility(View.VISIBLE);
            listViagens.setVisibility(View.GONE);
        } else {
            txtListaVazia.setVisibility(View.GONE);
            listViagens.setVisibility(View.VISIBLE);
            ArrayAdapter<Viagem> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    listaViagens
            );
            listViagens.setAdapter(adapter);
        }
    }
}