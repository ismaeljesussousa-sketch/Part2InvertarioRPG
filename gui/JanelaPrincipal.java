package gui;

import modelo.Arma;
import modelo.Armadura;
import modelo.Item;
import modelo.Pocao;
import servico.Inventario;
import servico.Persistencia;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class JanelaPrincipal extends JFrame {
    private static final String ARQUIVO = "inventario.csv";

    private final Inventario inventario = new Inventario();

    // Widgets de entrada
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Arma", "Armadura", "Pocao"});
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtPeso = new JTextField(8);
    private final JTextField txtValor = new JTextField(8);
    private final JLabel lblAtributo = new JLabel("Dano:");
    private final JTextField txtAtributo = new JTextField(8);
    private final JCheckBox chkEquipado = new JCheckBox("Equipado");

    // Tabela e status
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new String[]{"ID", "Tipo", "Nome", "Peso (kg)", "Valor", "Efeito", "Equipado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    private final JLabel lblStatus = new JLabel(" ");

    public JanelaPrincipal() {
        super("Inventario do Aventureiro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(montarFormulario(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);

        configurarEventos();
        carregarDoArquivo();
        atualizarTabela();

        setSize(820, 520);
        setLocationRelativeTo(null);
    }

    // ---------- Montagem da interface ----------

    private JPanel montarFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados do item"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; painel.add(new JLabel("Tipo:"), c);
        c.gridx = 1; painel.add(cbTipo, c);
        c.gridx = 2; painel.add(new JLabel("Nome:"), c);
        c.gridx = 3; painel.add(txtNome, c);

        c.gridx = 0; c.gridy = 1; painel.add(new JLabel("Peso (kg):"), c);
        c.gridx = 1; painel.add(txtPeso, c);
        c.gridx = 2; painel.add(new JLabel("Valor (moedas):"), c);
        c.gridx = 3; painel.add(txtValor, c);

        c.gridx = 0; c.gridy = 2; painel.add(lblAtributo, c);
        c.gridx = 1; painel.add(txtAtributo, c);
        c.gridx = 2; painel.add(chkEquipado, c);

        return painel;
    }

    private JScrollPane montarTabela() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        return new JScrollPane(tabela);
    }

    private JPanel montarRodape() {
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton btnAdicionar = new JButton("Adicionar");
        JButton btnAtualizar = new JButton("Atualizar selecionado");
        JButton btnRemover = new JButton("Remover selecionado");
        JButton btnLimpar = new JButton("Limpar campos");

        btnAdicionar.addActionListener(e -> adicionar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnRemover.addActionListener(e -> remover());
        btnLimpar.addActionListener(e -> limparCampos());

        botoes.add(btnAdicionar);
        botoes.add(btnAtualizar);
        botoes.add(btnRemover);
        botoes.add(btnLimpar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.CENTER);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 10));
        rodape.add(lblStatus, BorderLayout.SOUTH);
        return rodape;
    }

    private void configurarEventos() {
        // Troca o rótulo do atributo conforme o tipo escolhido
        cbTipo.addActionListener(e -> atualizarRotuloAtributo());

        // Ao selecionar uma linha, preenche o formulário
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });
    }

    private void atualizarRotuloAtributo() {
        String tipo = (String) cbTipo.getSelectedItem();
        if (tipo.equals("Arma")) {
            lblAtributo.setText("Dano:");
        } else if (tipo.equals("Armadura")) {
            lblAtributo.setText("Defesa:");
        } else {
            lblAtributo.setText("Cura (HP):");
        }
    }

    // ---------- Operações do CRUD ----------

    private void adicionar() {
        if (inventario.estaCheio()) {
            aviso("Inventario cheio! (max. " + Inventario.CAPACIDADE_MAXIMA + " itens)");
            return;
        }
        try {
            String nome = lerNome();
            double peso = lerPeso();
            int valor = lerValor();
            int atributo = lerAtributo();
            int id = inventario.gerarId();

            Item item;
            String tipo = (String) cbTipo.getSelectedItem();
            if (tipo.equals("Arma")) {
                item = new Arma(id, nome, peso, valor, atributo);
            } else if (tipo.equals("Armadura")) {
                item = new Armadura(id, nome, peso, valor, atributo);
            } else {
                item = new Pocao(id, nome, peso, valor, atributo);
            }
            item.setEquipado(chkEquipado.isSelected());

            inventario.adicionar(item);
            salvarNoArquivo();
            atualizarTabela();
            limparCampos();
            lblStatus.setText("Item adicionado com sucesso!");
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    private void atualizar() {
        Item item = itemSelecionado();
        if (item == null) {
            aviso("Selecione um item na tabela para atualizar.");
            return;
        }
        try {
            // valida tudo antes de alterar o item
            String nome = lerNome();
            double peso = lerPeso();
            int valor = lerValor();
            int atributo = lerAtributo();

            item.setNome(nome);
            item.setPeso(peso);
            item.setValor(valor);
            item.setEquipado(chkEquipado.isSelected());

            if (item instanceof Arma) {
                ((Arma) item).setDano(atributo);
            } else if (item instanceof Armadura) {
                ((Armadura) item).setDefesa(atributo);
            } else if (item instanceof Pocao) {
                ((Pocao) item).setCura(atributo);
            }

            salvarNoArquivo();
            atualizarTabela();
            limparCampos();
            lblStatus.setText("Item atualizado!");
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    private void remover() {
        Item item = itemSelecionado();
        if (item == null) {
            aviso("Selecione um item na tabela para remover.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Descartar \"" + item.getNome() + "\"?", "Confirmar remocao",
                JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            inventario.remover(item.getId());
            salvarNoArquivo();
            atualizarTabela();
            limparCampos();
            lblStatus.setText("Item descartado.");
        }
    }

    // ---------- Auxiliares da tabela / formulário ----------

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (Item item : inventario.listar()) {
            modeloTabela.addRow(new Object[]{
                    item.getId(), item.getTipo(), item.getNome(), item.getPeso(),
                    item.getValor(), item.getEfeito(), item.isEquipado() ? "Sim" : "Nao"
            });
        }
        lblStatus.setText("Itens: " + inventario.listar().size() + "/" + Inventario.CAPACIDADE_MAXIMA
                + "  |  Peso total: " + String.format("%.2f", inventario.pesoTotal()) + " kg");
    }

    private Item itemSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return null;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        return inventario.buscarPorId(id);
    }

    private void preencherFormulario() {
        Item item = itemSelecionado();
        if (item == null) {
            cbTipo.setEnabled(true);
            return;
        }
        cbTipo.setSelectedItem(item.getTipo());
        cbTipo.setEnabled(false); // o tipo de um item existente não muda
        txtNome.setText(item.getNome());
        txtPeso.setText(String.valueOf(item.getPeso()));
        txtValor.setText(String.valueOf(item.getValor()));
        chkEquipado.setSelected(item.isEquipado());

        if (item instanceof Arma) {
            txtAtributo.setText(String.valueOf(((Arma) item).getDano()));
        } else if (item instanceof Armadura) {
            txtAtributo.setText(String.valueOf(((Armadura) item).getDefesa()));
        } else if (item instanceof Pocao) {
            txtAtributo.setText(String.valueOf(((Pocao) item).getCura()));
        }
    }

    private void limparCampos() {
        tabela.clearSelection();
        cbTipo.setEnabled(true);
        cbTipo.setSelectedIndex(0);
        txtNome.setText("");
        txtPeso.setText("");
        txtValor.setText("");
        txtAtributo.setText("");
        chkEquipado.setSelected(false);
        atualizarRotuloAtributo();
    }

    // ---------- Validação (lança IllegalArgumentException com a mensagem) ----------

    private String lerNome() {
        String nome = txtNome.getText().trim();
        if (nome.length() < 2) {
            throw new IllegalArgumentException("O nome deve ter pelo menos 2 caracteres.");
        }
        return nome;
    }

    private double lerPeso() {
        try {
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(',', '.'));
            if (peso < 0.1 || peso > 100) {
                throw new IllegalArgumentException("O peso deve estar entre 0.1 e 100 kg.");
            }
            return peso;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Peso invalido. Digite um numero.");
        }
    }

    private int lerValor() {
        return lerInteiro(txtValor, "Valor", 0, 100000);
    }

    private int lerAtributo() {
        String nomeCampo = lblAtributo.getText().replace(":", "");
        return lerInteiro(txtAtributo, nomeCampo, 1, 999);
    }

    private int lerInteiro(JTextField campo, String nomeCampo, int min, int max) {
        try {
            int n = Integer.parseInt(campo.getText().trim());
            if (n < min || n > max) {
                throw new IllegalArgumentException(nomeCampo + " deve estar entre " + min + " e " + max + ".");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nomeCampo + " invalido. Digite um numero inteiro.");
        }
    }

    // ---------- Persistência ----------

    private void carregarDoArquivo() {
        try {
            Persistencia.carregar(inventario, ARQUIVO);
        } catch (IOException e) {
            aviso("Erro ao ler o arquivo " + ARQUIVO + ": " + e.getMessage());
        }
    }

    private void salvarNoArquivo() {
        try {
            Persistencia.salvar(inventario, ARQUIVO);
        } catch (IOException e) {
            aviso("Erro ao salvar o arquivo " + ARQUIVO + ": " + e.getMessage());
        }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}