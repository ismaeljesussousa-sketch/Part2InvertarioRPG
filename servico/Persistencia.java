package servico;

import modelo.Arma;
import modelo.Armadura;
import modelo.Item;
import modelo.Pocao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Salva e carrega o inventário em um arquivo CSV.
 * Formato de cada linha: tipo;id;nome;peso;valor;equipado;atributo
 */
public class Persistencia {
    private static final String SEP = ";";

    public static void salvar(Inventario inventario, String caminho) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add("tipo;id;nome;peso;valor;equipado;atributo");

        for (Item item : inventario.listar()) {
            int atributo = 0;
            if (item instanceof Arma) {
                atributo = ((Arma) item).getDano();
            } else if (item instanceof Armadura) {
                atributo = ((Armadura) item).getDefesa();
            } else if (item instanceof Pocao) {
                atributo = ((Pocao) item).getCura();
            }

            String nomeLimpo = item.getNome().replace(SEP, ",");
            linhas.add(item.getTipo() + SEP + item.getId() + SEP + nomeLimpo + SEP
                    + item.getPeso() + SEP + item.getValor() + SEP
                    + item.isEquipado() + SEP + atributo);
        }

        Files.write(Paths.get(caminho), linhas, StandardCharsets.UTF_8);
    }

    public static void carregar(Inventario inventario, String caminho) throws IOException {
        Path path = Paths.get(caminho);
        if (!Files.exists(path)) {
            return; // primeira execução: ainda não há arquivo
        }

        List<String> linhas = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 1; i < linhas.size(); i++) { // pula o cabeçalho
            String linha = linhas.get(i).trim();
            if (linha.isEmpty()) {
                continue;
            }
            try {
                String[] p = linha.split(SEP);
                String tipo = p[0];
                int id = Integer.parseInt(p[1]);
                String nome = p[2];
                double peso = Double.parseDouble(p[3]);
                int valor = Integer.parseInt(p[4]);
                boolean equipado = Boolean.parseBoolean(p[5]);
                int atributo = Integer.parseInt(p[6]);

                Item item;
                if (tipo.equals("Arma")) {
                    item = new Arma(id, nome, peso, valor, atributo);
                } else if (tipo.equals("Armadura")) {
                    item = new Armadura(id, nome, peso, valor, atributo);
                } else if (tipo.equals("Pocao")) {
                    item = new Pocao(id, nome, peso, valor, atributo);
                } else {
                    continue;
                }
                item.setEquipado(equipado);
                inventario.adicionarCarregado(item);
            } catch (RuntimeException e) {
                System.out.println("Linha ignorada (formato invalido): " + linha);
            }
        }
    }
}