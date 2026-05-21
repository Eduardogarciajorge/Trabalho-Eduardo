package ao.universidade.poo.biblioteca;

public class Livro {

    private String designacao;
    private String responsavel;
    private String registoIsbn; // 13 digitos obrigatorio
    private boolean acessivel = true;
    private int totalConsultas = 0; // funcionalidade extra: contador de consultas

    public Livro(String designacao, String responsavel, String registoIsbn) {
        atribuirDesignacao(designacao);
        atribuirResponsavel(responsavel);
        atribuirRegistoIsbn(registoIsbn);
    }

    public String getDesignacao() { return designacao; }

    public void atribuirDesignacao(String designacao) {
        if (designacao == null || designacao.isBlank())
            throw new IllegalArgumentException("Designacao nao pode ser vazia");
        this.designacao = designacao;
    }

    public String getResponsavel() { return responsavel; }

    public void atribuirResponsavel(String responsavel) {
        if (responsavel == null || responsavel.isBlank())
            throw new IllegalArgumentException("Responsavel invalido");
        this.responsavel = responsavel;
    }

    public String getRegistoIsbn() { return registoIsbn; }

    public void atribuirRegistoIsbn(String registoIsbn) {
        if (registoIsbn == null || registoIsbn.length() != 13)
            throw new IllegalArgumentException("Registo ISBN requer exactamente 13 caracteres");
        this.registoIsbn = registoIsbn;
    }

    public boolean isAcessivel() { return acessivel; }

    public void setAcessivel(boolean acessivel) { this.acessivel = acessivel; }

    public int getTotalConsultas() { return totalConsultas; }

    public boolean cederLivro() {
        if (!acessivel) return false;
        acessivel = false;
        totalConsultas++; // funcionalidade extra: incrementa contador
        return true;
    }

    public void receberLivro() {
        acessivel = true;
    }

    public String resumo() {
        return String.format("ISBN:%s | %s / %s | Estado:%s | Consultas:%d",
                registoIsbn, designacao, responsavel,
                acessivel ? "Livre" : "Cedido", totalConsultas);
    }

    // Formato JSON-like: {"isbn":"...","titulo":"...","autor":"...","acessivel":...,"consultas":N}
    public String exportarJSON() {
        return String.format("{\"isbn\":\"%s\",\"titulo\":\"%s\",\"autor\":\"%s\",\"acessivel\":%b,\"consultas\":%d}",
                registoIsbn, designacao, responsavel, acessivel, totalConsultas);
    }

    public static Livro importarJSON(String linha) {
        try {
            String isbn      = extrairValor(linha, "isbn");
            String titulo    = extrairValor(linha, "titulo");
            String autor     = extrairValor(linha, "autor");
            boolean acessivel = Boolean.parseBoolean(extrairValorSimples(linha, "acessivel"));
            int consultas    = Integer.parseInt(extrairValorSimples(linha, "consultas"));
            Livro l = new Livro(titulo, autor, isbn);
            l.setAcessivel(acessivel);
            l.totalConsultas = consultas;
            return l;
        } catch (Exception e) {
            throw new IllegalArgumentException("Linha JSON invalida: " + linha);
        }
    }

    // Extrai valor de campo string: "chave":"valor"
    private static String extrairValor(String json, String chave) {
        String padrao = "\"" + chave + "\":\"";
        int inicio = json.indexOf(padrao) + padrao.length();
        int fim = json.indexOf("\"", inicio);
        return json.substring(inicio, fim);
    }

    // Extrai valor de campo não-string: "chave":valor
    private static String extrairValorSimples(String json, String chave) {
        String padrao = "\"" + chave + "\":";
        int inicio = json.indexOf(padrao) + padrao.length();
        int fim = json.indexOf(",", inicio);
        if (fim == -1) fim = json.indexOf("}", inicio);
        return json.substring(inicio, fim).trim();
    }

    @Override
    public String toString() { return resumo(); }
}
