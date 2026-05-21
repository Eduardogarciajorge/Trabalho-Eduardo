package ao.universidade.poo.biblioteca;

import java.util.ArrayList;
import java.util.List;

public class Aluno {

    private String identificacao;
    private String codigoRegisto;
    private String formacao;
    private List<Livro> livrosActivos    = new ArrayList<>();
    private List<String> historicoISBN  = new ArrayList<>(); // funcionalidade extra: historico

    public Aluno(String identificacao, String codigoRegisto, String formacao) {
        definirIdentificacao(identificacao);
        definirCodigoRegisto(codigoRegisto);
        definirFormacao(formacao);
    }

    public String getIdentificacao() { return identificacao; }

    public void definirIdentificacao(String identificacao) {
        if (identificacao == null || identificacao.isBlank())
            throw new IllegalArgumentException("Identificacao invalida");
        this.identificacao = identificacao;
    }

    public String getCodigoRegisto() { return codigoRegisto; }

    public void definirCodigoRegisto(String codigoRegisto) {
        if (codigoRegisto == null || codigoRegisto.isBlank())
            throw new IllegalArgumentException("Codigo de registo invalido");
        this.codigoRegisto = codigoRegisto;
    }

    public String getFormacao() { return formacao; }

    public void definirFormacao(String formacao) {
        if (formacao == null) formacao = "";
        this.formacao = formacao;
    }

    public List<Livro> getLivrosActivos() {
        return new ArrayList<>(livrosActivos);
    }

    /** Funcionalidade extra: devolve o historico completo de ISBNs ja requisitados */
    public List<String> getHistoricoISBN() {
        return new ArrayList<>(historicoISBN);
    }

    public boolean solicitarLivro(Livro livro) {
        if (livro == null) throw new IllegalArgumentException("Livro nulo");
        if (!livro.cederLivro()) return false;
        livrosActivos.add(livro);
        if (!historicoISBN.contains(livro.getRegistoIsbn()))
            historicoISBN.add(livro.getRegistoIsbn()); // regista no historico
        return true;
    }

    public boolean restituirLivro(Livro livro) {
        if (livro == null) throw new IllegalArgumentException("Livro nulo");
        boolean retirado = livrosActivos.remove(livro);
        if (retirado) livro.receberLivro();
        return retirado;
    }

    public String apresentarLivrosActivos() {
        if (livrosActivos.isEmpty())
            return identificacao + " nao tem livros activos.";
        StringBuilder sb = new StringBuilder(identificacao + " — Livros activos:\n");
        for (Livro l : livrosActivos)
            sb.append("   * ").append(l.resumo()).append("\n");
        return sb.toString();
    }

    /** Funcionalidade extra: mostra o historico de todos os livros ja requisitados */
    public String apresentarHistorico() {
        if (historicoISBN.isEmpty())
            return identificacao + " nao tem historico de requisicoes.";
        StringBuilder sb = new StringBuilder(identificacao + " — Historico de ISBNs requisitados:\n");
        for (String isbn : historicoISBN)
            sb.append("   - ").append(isbn).append("\n");
        return sb.toString();
    }

    // Formato JSON-like por linha:
    // {"registo":"...","nome":"...","formacao":"...","activos":"isbn1,isbn2","historico":"isbn1,isbn2"}
    public String exportarJSON() {
        StringBuilder activos = new StringBuilder();
        for (int i = 0; i < livrosActivos.size(); i++) {
            if (i > 0) activos.append(",");
            activos.append(livrosActivos.get(i).getRegistoIsbn());
        }
        StringBuilder hist = new StringBuilder();
        for (int i = 0; i < historicoISBN.size(); i++) {
            if (i > 0) hist.append(",");
            hist.append(historicoISBN.get(i));
        }
        return String.format("{\"registo\":\"%s\",\"nome\":\"%s\",\"formacao\":\"%s\",\"activos\":\"%s\",\"historico\":\"%s\"}",
                codigoRegisto, identificacao, formacao, activos, hist);
    }

    @Override
    public String toString() {
        return identificacao + " | Registo: " + codigoRegisto + " | Formacao: " + formacao;
    }
}
