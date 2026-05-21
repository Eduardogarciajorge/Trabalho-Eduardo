package ao.universidade.poo.biblioteca;

import java.util.List;
import java.util.Scanner;

/**
 * SistemaBiblioteca — Aplicacao interativa de gestao de repositorio bibliografico.
 * Funcionalidades extras: historico de requisicoes por utilizador e ranking de consultas.
 * Persistencia em formato JSON-like (repositorio_obras.json, repositorio_utilizadores.json).
 *
 * Aula Pratica POO Java — UNIKIVI, 2026.
 */
public class BibliotecaApp {

    private static final Scanner leitor    = new Scanner(System.in);
    private static final Biblioteca sistema = new Biblioteca();

    public static void main(String[] args) {
        System.out.println("#################################################");
        System.out.println("#   SISTEMA BIBLIOGRAFICO DIGITAL — UNIKIVI    #");
        System.out.println("#   Historico de requisicoes | Ranking obras    #");
        System.out.println("#################################################");

        sistema.carregarTudo();

        boolean activo = true;
        while (activo) {
            mostrarOpcoes();
            int escolha = lerNumero("=> Escolha: ");
            System.out.println();
            switch (escolha) {
                case 1  -> incluirNovaObra();
                case 2  -> incluirNovoUtilizador();
                case 3  -> efectuarEmprestimo();
                case 4  -> efectuarDevolucao();
                case 5  -> sistema.listarRepositorio();
                case 6  -> sistema.listarAcessiveis();
                case 7  -> sistema.listarUtilizadores();
                case 8  -> consultarUtilizador();
                case 9  -> verHistoricoUtilizador();   // funcionalidade extra
                case 10 -> sistema.exibirRankingConsultas(); // funcionalidade extra
                case 11 -> pesquisarObra();
                case 12 -> {
                    sistema.gravarTudo();
                    System.out.println("Dados gravados com sucesso.");
                }
                case 0  -> {
                    sistema.gravarTudo();
                    System.out.println("Sistema encerrado. Dados gravados. Ate proxima!");
                    activo = false;
                }
                default -> System.out.println("Escolha invalida. Verifique as opcoes.");
            }
            System.out.println();
        }
        leitor.close();
    }

    private static void mostrarOpcoes() {
        System.out.println("========== OPCOES DO SISTEMA ==========");
        System.out.println("  1  > Incluir nova obra no repositorio");
        System.out.println("  2  > Incluir novo utilizador");
        System.out.println("  3  > Efectuar emprestimo");
        System.out.println("  4  > Efectuar devolucao");
        System.out.println("  5  > Listar repositorio completo");
        System.out.println("  6  > Listar obras acessiveis");
        System.out.println("  7  > Listar utilizadores");
        System.out.println("  8  > Consultar emprestimos activos");
        System.out.println("  9  > Ver historico de requisicoes [EXTRA]");
        System.out.println(" 10  > Ranking de obras mais consultadas [EXTRA]");
        System.out.println(" 11  > Pesquisar obra");
        System.out.println(" 12  > Gravar dados manualmente");
        System.out.println("  0  > Encerrar sistema");
        System.out.println("========================================");
    }

    private static void incluirNovaObra() {
        System.out.println("--- Incluir Obra ---");
        String designacao  = lerTexto("Designacao da obra: ");
        String responsavel = lerTexto("Responsavel (autor): ");
        String isbn        = lerIsbn();
        try {
            sistema.incluirObra(new Livro(designacao, responsavel, isbn));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao incluir obra: " + e.getMessage());
        }
    }

    private static void incluirNovoUtilizador() {
        System.out.println("--- Incluir Utilizador ---");
        String nome     = lerTexto("Identificacao (nome): ");
        String registo  = lerTexto("Codigo de registo: ");
        String formacao = lerTexto("Area de formacao: ");
        try {
            sistema.incluirUtilizador(new Aluno(nome, registo, formacao));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao incluir utilizador: " + e.getMessage());
        }
    }

    private static void efectuarEmprestimo() {
        System.out.println("--- Emprestimo ---");
        String registo = lerTexto("Codigo de registo do utilizador: ");
        String isbn    = lerTexto("ISBN da obra (13 digitos): ");
        sistema.efectuarEmprestimo(registo, isbn);
    }

    private static void efectuarDevolucao() {
        System.out.println("--- Devolucao ---");
        String registo = lerTexto("Codigo de registo do utilizador: ");
        String isbn    = lerTexto("ISBN da obra (13 digitos): ");
        sistema.efectuarDevolucao(registo, isbn);
    }

    private static void consultarUtilizador() {
        String registo = lerTexto("Codigo de registo: ");
        Aluno a = sistema.pesquisarUtilizadorPorRegisto(registo);
        if (a == null) System.out.println("Utilizador nao encontrado.");
        else System.out.println(a.apresentarLivrosActivos());
    }

    /** Funcionalidade extra: mostra historico completo de requisicoes */
    private static void verHistoricoUtilizador() {
        System.out.println("--- Historico de Requisicoes ---");
        String registo = lerTexto("Codigo de registo: ");
        Aluno a = sistema.pesquisarUtilizadorPorRegisto(registo);
        if (a == null) { System.out.println("Utilizador nao encontrado."); return; }
        System.out.println(a.apresentarHistorico());
        // Mostra detalhes das obras do historico
        List<String> hist = a.getHistoricoISBN();
        if (!hist.isEmpty()) {
            System.out.println("Detalhes das obras requisitadas:");
            for (String isbn : hist) {
                Livro l = sistema.pesquisarPorCodigo(isbn);
                if (l != null) System.out.println("  " + l.resumo());
            }
        }
    }

    private static void pesquisarObra() {
        System.out.println("--- Pesquisar Obra ---");
        System.out.println("  1 - Por designacao");
        System.out.println("  2 - Por responsavel");
        System.out.println("  3 - Por ISBN");
        int op = lerNumero("Escolha: ");
        switch (op) {
            case 1 -> { String d = lerTexto("Designacao: "); apresentarLista(sistema.pesquisarPorDesignacao(d)); }
            case 2 -> { String r = lerTexto("Responsavel: "); apresentarLista(sistema.pesquisarPorResponsavel(r)); }
            case 3 -> {
                String i = lerTexto("ISBN (13 digitos): ");
                Livro l = sistema.pesquisarPorCodigo(i);
                if (l == null) System.out.println("Obra nao encontrada.");
                else System.out.println("Encontrada: " + l.resumo());
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private static void apresentarLista(List<Livro> lista) {
        if (lista.isEmpty()) { System.out.println("Nenhuma obra encontrada."); return; }
        System.out.println("Resultados (" + lista.size() + "):");
        lista.forEach(l -> System.out.println("  >> " + l.resumo()));
    }

    private static String lerTexto(String msg) {
        System.out.print(msg);
        return leitor.nextLine().trim();
    }

    private static int lerNumero(String msg) {
        System.out.print(msg);
        try { return Integer.parseInt(leitor.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private static String lerIsbn() {
        while (true) {
            System.out.print("ISBN (exactamente 13 caracteres): ");
            String isbn = leitor.nextLine().trim();
            if (isbn.length() == 13) return isbn;
            System.out.println("  ATENCAO: ISBN invalido! Necessario exactamente 13 caracteres.");
        }
    }
}
