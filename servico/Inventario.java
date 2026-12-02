package servico;

import modelo.Item;
import java.util.ArrayList;

public class Inventario {
    public static final int CAPACIDADE_MAXIMA = 20;

    private ArrayList<Item> itens = new ArrayList<>();
    private int proximoId = 1;

    public int gerarId() {
        return proximoId++;
    }

    public boolean estaCheio() {
        return itens.size() >= CAPACIDADE_MAXIMA;
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    
    public void adicionar(Item item) {
        itens.add(item);
    }

    // NOVO: adiciona um item lido do arquivo, mantendo o proximoId consistente
    public void adicionarCarregado(Item item) {
        itens.add(item);
        if (item.getId() >= proximoId) {
            proximoId = item.getId() + 1;
        }
    }

    
    public ArrayList<Item> listar() {
        return itens;
    }

    public Item buscarPorId(int id) {
        for (Item item : itens) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    
    public boolean remover(int id) {
        Item item = buscarPorId(id);
        if (item == null) {
            return false;
        }
        itens.remove(item);
        return true;
    }

    public double pesoTotal() {
        double total = 0;
        for (Item item : itens) {
            total += item.getPeso();
        }
        return total;
    }
}