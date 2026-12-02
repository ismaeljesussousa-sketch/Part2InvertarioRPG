package modelo;

public abstract class Item {
    private int id;
    private String nome;
    private double peso;
    private int valor;
    private boolean equipado; // NOVO: usado pelo checkbox da GUI

    public Item(int id, String nome, double peso, int valor) {
        this.id = id;
        this.nome = nome;
        this.peso = peso;
        this.valor = valor;
        this.equipado = false;
    }

    public abstract String getTipo();
    public abstract String getEfeito();

    public int getId() { return id; }
    public String getNome() { return nome; }
    public double getPeso() { return peso; }
    public int getValor() { return valor; }
    public boolean isEquipado() { return equipado; }

    public void setNome(String nome) { this.nome = nome; }
    public void setPeso(double peso) { this.peso = peso; }
    public void setValor(int valor) { this.valor = valor; }
    public void setEquipado(boolean equipado) { this.equipado = equipado; }

    @Override
    public String toString() {
        return "[" + id + "] " + getTipo() + " | " + nome + " | " + peso + " kg | "
                + valor + " moedas | " + getEfeito() + (equipado ? " | Equipado" : "");
    }
}