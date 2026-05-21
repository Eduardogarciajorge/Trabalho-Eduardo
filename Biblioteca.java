package ao.universidade.poo.biblioteca;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio: gere o catalogo de obras e lista de utilizadores.
 * Persistencia em formato JSON-like (um objecto por linha).
 * Ficheiros: repositorio_obras.json e repositorio_utilizadores.json
 */
public class Biblioteca {

    private List<Livro> repositorio    = new ArrayList<>();
    private List<Aluno> utilizadores   = new ArrayList<>();

    private static final String FICHEIRO_OBRAS = "repositorio_obras.json";
    private static final String FICHEIRO_UTIL  = "repositorio_utilizadores.json";

    // ------------------------------------------------------------------ //
    //  OBRAS
    // ------------------------------------------------------------------ //

    public void incluirObra(Livro livro) {
        if (livro == null) throw new IllegalArgumentException("Livro nulo");
        repositorio.add(livro);
        System.out.println("Obra incluida: " + livro.resumo());
    }

    public Livro pesquisarPorCodigo(String isbn) {
        for (Livro l : repositorio)
            if (l.getRegistoIsbn().equals(isbn)) return l;
        return null;
    }

    public List<Livro> pesquisarPorDesignacao(String designacao) {
        List<Livro> res = new ArrayList<>();
        for (Livro l : repositorio)
            if (l.getDesignacao().toLowerCase().contains(designacao.toLowerCase()))
                res.add(l);
        return res;
    }

    public List<Livro> pesquisarPorResponsavel(String responsavel) {
        List<Livro> res = new ArrayList<>();
        for (Livro l : repositorio)
            if (l.getResponsavel().toLowerCase().contains(responsavel.toLowerCase()))
                res.add(l);
        return res;
    }

    /** Funcionalidade extra: lista os livros mais consultados */
    public void exibirRankingConsultas() {
        if (repositorio.isEmpty()) { System.out.println("Repositorio vazio."); return; }
        System.out.println("===== RANKING DE CONSULTAS =====");
        repositorio.stream()
                .sorted((a, b) -> b.getTotalConsultas() - a.getTotalConsultas())
                .forEach(l -> System.out.printf("  [%d consultas] %s%n",
                        l.getTotalConsultas(), l.getDesignacao()));
    }

    public List<Livro> getRepositorio() { return new ArrayList<>(repositorio); }

    // ------------------------------------------------------------------ //
    //  UTILIZADORES
    // ------------------------------------------------------------------ //

    public void incluirUtilizador(Aluno aluno) {
        if (aluno == null) throw new IllegalArgumentException("Aluno nulo");
        utilizadores.add(aluno);
        System.out.println("Utilizador incluido: " + aluno);
    }

    public Aluno pesquisarUtilizadorPorRegisto(String codigoRegisto) {
        for (Aluno a : utilizadores)
            if (a.getCodigoRegisto().equals(codigoRegisto)) return a;
        return null;
    }

    public List<Aluno> getUtilizadores() { return new ArrayList<>(utilizadores); }

    // ------------------------------------------------------------------ //
    //  EMPRÉSTIMOS
    // ------------------------------------------------------------------ //

    public boolean efectuarEmprestimo(String codigoRegisto, String isbn) {
        Aluno a = pesquisarUtilizadorPorRegisto(codigoRegisto);
        if (a == null) { System.out.println("Utilizador nao encontrado: " + codigoRegisto); return false; }
        Livro l = pesquisarPorCodigo(isbn);
        if (l == null) { System.out.println("Obra nao encontrada: " + isbn); return false; }
        boolean ok = a.solicitarLivro(l);
        if (ok) System.out.println("Emprestimo efectuado: " + a.getIdentificacao() + " -> " + l.getDesignacao());
        else    System.out.println("Obra indisponivel para emprestimo.");
        return ok;
    }

    public boolean efectuarDevolucao(String codigoRegisto, String isbn) {
        Aluno a = pesquisarUtilizadorPorRegisto(codigoRegisto);
        if (a == null) { System.out.println("Utilizador nao encontrado: " + codigoRegisto); return false; }
        Livro l = pesquisarPorCodigo(isbn);
        if (l == null) { System.out.println("Obra nao encontrada: " + isbn); return false; }
        boolean ok = a.restituirLivro(l);
        if (ok) System.out.println("Devolucao efectuada: " + a.getIdentificacao() + " -> " + l.getDesignacao());
        else    System.out.println("Este utilizador nao tem esta obra.");
        return ok;
    }

    // ------------------------------------------------------------------ //
    //  PERSISTÊNCIA JSON-LIKE (um objecto por linha)
    // ------------------------------------------------------------------ //

    public void gravarObras() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FICHEIRO_OBRAS))) {
            for (Livro l : repositorio) pw.println(l.exportarJSON());
            System.out.println("Obras gravadas em " + FICHEIRO_OBRAS + " (" + repositorio.size() + ").");
        } catch (IOException e) {
            System.out.println("Erro ao gravar obras: " + e.getMessage());
        }
    }

    public void carregarObras() {
        File f = new File(FICHEIRO_OBRAS);
        if (!f.exists()) { System.out.println(FICHEIRO_OBRAS + " nao encontrado. Repositorio vazio."); return; }
        repositorio.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (!linha.isBlank()) {
                    try { repositorio.add(Livro.importarJSON(linha)); }
                    catch (Exception e) { System.out.println("Linha ignorada: " + linha); }
                }
            }
            System.out.println("Obras carregadas: " + repositorio.size());
        } catch (IOException e) {
            System.out.println("Erro ao carregar obras: " + e.getMessage());
        }
    }

    public void gravarUtilizadores() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FICHEIRO_UTIL))) {
            for (Aluno a : utilizadores) pw.println(a.exportarJSON());
            System.out.println("Utilizadores gravados em " + FICHEIRO_UTIL + " (" + utilizadores.size() + ").");
        } catch (IOException e) {
            System.out.println("Erro ao gravar utilizadores: " + e.getMessage());
        }
    }

    public void carregarUtilizadores() {
        File f = new File(FICHEIRO_UTIL);
        if (!f.exists()) { System.out.println(FICHEIRO_UTIL + " nao encontrado. Lista vazia."); return; }
        utilizadores.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (!linha.isBlank()) {
                    try {
                        String registo  = extrairValor(linha, "registo");
                        String nome     = extrairValor(linha, "nome");
                        String formacao = extrairValor(linha, "formacao");
                        String activos  = extrairValor(linha, "activos");
                        String historico = extrairValor(linha, "historico");

                        Aluno a = new Aluno(nome, registo, formacao);

                        // Relinkar activos
                        if (!activos.isBlank()) {
                            for (String isbn : activos.split(",")) {
                                Livro l = pesquisarPorCodigo(isbn.trim());
                                if (l != null) { l.setAcessivel(false); injectarActivo(a, l); }
                            }
                        }
                        // Restaurar historico
                        if (!historico.isBlank()) {
                            for (String isbn : historico.split(","))
                                injectarHistorico(a, isbn.trim());
                        }
                        utilizadores.add(a);
                    } catch (Exception e) {
                        System.out.println("Linha de utilizador ignorada: " + linha);
                    }
                }
            }
            System.out.println("Utilizadores carregados: " + utilizadores.size());
        } catch (IOException e) {
            System.out.println("Erro ao carregar utilizadores: " + e.getMessage());
        }
    }

    private static String extrairValor(String json, String chave) {
        String padrao = "\"" + chave + "\":\"";
        int inicio = json.indexOf(padrao) + padrao.length();
        int fim = json.indexOf("\"", inicio);
        return json.substring(inicio, fim);
    }

    private void injectarActivo(Aluno aluno, Livro livro) {
        try {
            java.lang.reflect.Field f = Aluno.class.getDeclaredField("livrosActivos");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Livro> lista = (List<Livro>) f.get(aluno);
            lista.add(livro);
        } catch (Exception e) { System.out.println("Aviso: nao foi possivel relinkar " + livro.getRegistoIsbn()); }
    }

    private void injectarHistorico(Aluno aluno, String isbn) {
        try {
            java.lang.reflect.Field f = Aluno.class.getDeclaredField("historicoISBN");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> lista = (List<String>) f.get(aluno);
            if (!lista.contains(isbn)) lista.add(isbn);
        } catch (Exception e) { System.out.println("Aviso: nao foi possivel restaurar historico " + isbn); }
    }

    public void gravarTudo()    { gravarObras();    gravarUtilizadores(); }
    public void carregarTudo()  { carregarObras();  carregarUtilizadores(); }

    // ------------------------------------------------------------------ //
    //  RELATÓRIOS
    // ------------------------------------------------------------------ //

    public void listarRepositorio() {
        if (repositorio.isEmpty()) { System.out.println("Repositorio vazio."); return; }
        System.out.println("===== REPOSITORIO (" + repositorio.size() + " obras) =====");
        for (int i = 0; i < repositorio.size(); i++)
            System.out.printf("  %02d. %s%n", i + 1, repositorio.get(i).resumo());
    }

    public void listarAcessiveis() {
        System.out.println("===== OBRAS ACESSIVEIS =====");
        boolean alguma = false;
        for (Livro l : repositorio)
            if (l.isAcessivel()) { System.out.println("  " + l.resumo()); alguma = true; }
        if (!alguma) System.out.println("  Nenhuma obra acessivel.");
    }

    public void listarUtilizadores() {
        if (utilizadores.isEmpty()) { System.out.println("Nenhum utilizador."); return; }
        System.out.println("===== UTILIZADORES (" + utilizadores.size() + ") =====");
        for (int i = 0; i < utilizadores.size(); i++)
            System.out.printf("  %02d. %s [%d activos]%n",
                    i + 1, utilizadores.get(i), utilizadores.get(i).getLivrosActivos().size());
    }
}
