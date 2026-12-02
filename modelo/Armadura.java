package modelo;

public class Armadura extends Item {
    private int defesa;

    public Armadura(int id, String nome, double peso, int valor, int defesa) {
        super(id, nome, peso, valor);
        this.defesa = defesa;
    }

    public int getDefesa() { return defesa; }
    public void setDefesa(int defesa) { this.defesa = defesa; }

    @Override
    public String getTipo() { return "Armadura"; }

    @Override
    public String getEfeito() { return "Defesa: " + defesa; }
}