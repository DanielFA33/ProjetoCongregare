package congregare.membro.controlador;

import com.br.congregare.cliente.ClienteIgreja;
import congregare.congregare.utilitarios.CongregacaoServico;
import congregare.congregare.utilitarios.DizimoServico;
import congregare.congregare.utilitarios.Estado;
import congregare.congregare.utilitarios.JasperRelatorio;
import congregare.congregare.utilitarios.MembroServico;
import congregare.congregare.utilitarios.Mensagem;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import pricipal.pessoa.pessoa.Congregacao;
import pricipal.pessoa.pessoa.Dizimo;
import pricipal.pessoa.pessoa.Endereco;
import pricipal.pessoa.pessoa.FechamentoDiario;
import pricipal.pessoa.pessoa.Membro;
import pricipal.pessoa.pessoa.Missao;
import pricipal.pessoa.pessoa.Ofertas;
import pricipal.pessoa.pessoa.Saida;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import org.primefaces.PrimeFaces;

@Named
@ViewScoped
public class DashBoradManagerCongregacao implements Serializable {

    @EJB
    private CongregacaoServico congregacaoServico;

    @EJB
    private DizimoServico dizimoServico;

    @EJB
    private MembroServico membroServico;

    @EJB
    private JasperRelatorio jasperRelatorio;

    private String tipoRelatorio; // Dizimos, Missoes, Ofertas, Fechamento
    private Date dataInicio;
    private Date dataFim;
    private Congregacao congregacaoSelecionada;
    private Dizimo comprovanteDizimo;
    private Dizimo dizimo;
    private List<Dizimo> dizimos;

    private Congregacao congregacao;
    private Endereco endereco;
    private List<Congregacao> congregacoes;

    private Membro membro;
    private List<Membro> membros;

    private Ofertas oferta;
    private List<Ofertas> ofertas;

    private Missao missao;
    private List<Missao> missoes;

    private ClienteIgreja cliente;

    private List<Estado> estados;
    private List<Saida> saidas;

    private Saida saida;

    private FechamentoDiario fechamento;

    private Long congregacaoIdFiltro;

    private Missao comprovanteMissao;
    private boolean exibirDialogComprovante = false;

    // Totais
    private BigDecimal totalDizimos = BigDecimal.ZERO;
    private BigDecimal totalOfertas = BigDecimal.ZERO;
    private BigDecimal totalMissoes = BigDecimal.ZERO;
    private BigDecimal totalSaidas = BigDecimal.ZERO;
    private BigDecimal saldoFinal = BigDecimal.ZERO;

    private String observacoes;

    private BigDecimal porcentagem;
    private BigDecimal salarioPastor;

    private double totalDizimo;
    private double totalOferta;
    private double totalMissao;
    private double totalSaida;
    private double saldo;
    // Busca
    private String termoBusca;
    private String buscaMembro;

    private Map<Long, Long> mapaQtdMembros = new HashMap<>();
    private Long totalGeralMembros = 0L;
    // Flags de UI
    private boolean mostrarBotaoSalvar = true;
    private boolean mostrarBotaoAlterarStatus = false;

    public DashBoradManagerCongregacao() {
        estados = Arrays.asList(Estado.values());

    }

    @PostConstruct
    public void init() {
        // 1️⃣ Garantir que o cliente está definido (pegar da sessão, por exemplo)
        if (cliente == null) {
            cliente = (ClienteIgreja) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("clienteLogado");

            if (cliente == null) {
                System.out.println("Cliente não definido. Não é possível inicializar o manager.");
                return; // interrompe a inicialização
            }
        }

        // 2️⃣ Inicializa entidades
        congregacao = new Congregacao();
        endereco = new Endereco();

        // 🔥 vínculo correto com o cliente e tenant
        endereco.setCliente(cliente);
        endereco.setTenantId(cliente.getSchemaNome());

        congregacao.setEndereco(endereco);
        congregacao.setCliente(cliente);
        congregacao.setTenantId(cliente.getSchemaNome());

        dizimo = new Dizimo();
        oferta = new Ofertas();
        missao = new Missao();
        membro = new Membro();
        saida = new Saida();
        fechamento = new FechamentoDiario();

        // 3️⃣ Inicializa listas
        congregacoes = new ArrayList<>();
        ofertas = new ArrayList<>();
        missoes = new ArrayList<>();
        membros = new ArrayList<>();
        saidas = new ArrayList<>();
        dizimos = new ArrayList<>();

        saida.setData(new Date());

        // 4️⃣ Carrega totais financeiros do cliente logado
        carregarTotais();
        carregarDados();

        // 5️⃣ Carrega congregações do cliente para o selectOneMenu
        congregacoes = congregacaoServico.buscarPorCliente(cliente);

        // carrega quantidade de membros por congregação
        carregarDadosMembros();
    }

    public void salvarCongregacao() {
        try {
            if (congregacaoServico.existePorNome(congregacao.getNome())) {
                Mensagem.msgAlerta("Já existe uma congregação cadastrada com este nome!");
                return;
            }

            congregacao.setCliente(cliente);
            congregacao.setTenantId(cliente.getSchemaNome());

            // 🔥 ESSA LINHA RESOLVE O PROBLEMA
            congregacao.setAtivo(true);

            if (congregacao.getEndereco() != null) {
                congregacao.getEndereco().setCliente(cliente);
                congregacao.getEndereco().setTenantId(cliente.getSchemaNome());
            }

            congregacaoServico.salvarCongregacao(congregacao);

            Mensagem.msg("Congregação salva com sucesso!");
            limparCampos();

            // 🔄 Atualiza lista na tela
            congregacoes = congregacaoServico.buscarPorCliente(cliente);

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao salvar congregação: " + e.getMessage());
        }
    }

    public void carregarDadosMembros() {
        if (congregacoes == null || congregacoes.isEmpty()) {
            congregacoes = congregacaoServico.buscarPorCliente(cliente);
        }

        mapaQtdMembros.clear();
        totalGeralMembros = 0L;

        for (Congregacao c : congregacoes) {
            Long qtd = membroServico.contarMembrosPorCongregacao(c);
            mapaQtdMembros.put(c.getId(), qtd);
            totalGeralMembros += qtd;

            System.out.println("Congregação: " + c.getNome() + " -> " + qtd + " membros");
        }

        System.out.println("TOTAL GERAL MEMBROS: " + totalGeralMembros);
    }

    public Long quantidadeMembrosPorCongregacao(Congregacao congregacao) {
        if (congregacao == null || congregacao.getId() == null) {
            return 0L;
        }
        return mapaQtdMembros.getOrDefault(congregacao.getId(), 0L);
    }

    public void limparCampos() {
        congregacao = new Congregacao();
        endereco = new Endereco();

        endereco.setCliente(cliente);
        endereco.setTenantId(cliente.getSchemaNome());

        congregacao.setEndereco(endereco);
        congregacao.setCliente(cliente);
        congregacao.setTenantId(cliente.getSchemaNome());
    }

    public void carregarTotais() {
        Date hoje = new Date();

        // 1. Usa o DizimoServico para dízimos
        this.totalDizimos = safe(dizimoServico.calcularTotalDizimos(hoje, cliente));

        // 2. Garante que os outros serviços também usem o search_path
        this.totalOfertas = safe(congregacaoServico.calcularTotalOfertas(hoje, cliente));
        this.totalMissoes = safe(congregacaoServico.calcularTotalMissoes(hoje, cliente));
        this.totalSaidas = safe(congregacaoServico.calcularTotalSaidas(hoje, cliente));

        this.saldoFinal = totalDizimos
                .add(totalOfertas)
                .add(totalMissoes)
                .subtract(totalSaidas);

        // DEBUG: Veja no console se o valor chegou no Java
        System.out.println("TOTAL DIZIMOS CARREGADO: " + this.totalDizimos);
    }

    private BigDecimal safe(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }

    public void cadastrarSaida() {
        try {
            saida.setCliente(cliente);

            congregacaoServico.salvarSaida(saida);

            init();
            Mensagem.msg("Saída cadastrada com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao salvar saída: " + e.getMessage());
        }
    }

    public void cadastrarOferta() {
        try {
            if (congregacao == null || congregacao.getId() == null) {
                Mensagem.msg("Selecione uma congregação.");
                return;
            }

            oferta.setCongregacao(congregacao); // ✅ importante
            oferta.setCliente(cliente);
            // oferta.setTenantId(...) é opcional no schema-tenant, pode remover
            // oferta.setTenantId(cliente.getSchemaNome());

            if (oferta.getData() == null) {
                oferta.setData(new Date());
            }

            congregacaoServico.salvarOferta(oferta);

            oferta = new Ofertas();
            carregarTotais();
            Mensagem.msg("Oferta cadastrada com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao salvar oferta.");
        }
    }

    public void cadastroMissao() {
        // 1. Validações de segurança
        if (congregacao == null || congregacao.getId() == null) {
            Mensagem.msg("Selecione uma congregação antes de salvar.");
            return;
        }

        if (membro == null || membro.getId() == null) {
            Mensagem.msg("Selecione um membro antes de salvar.");
            return;
        }

        try {
            // Log de conferência no console
            System.out.println("Salvando Missão - Membro: " + membro.getNome() + " (ID: " + membro.getId() + ")");

            // 2. Configuração do objeto Missao
            missao.setCliente(cliente);
            missao.setMembro(membro);
            missao.setCongregacao(congregacao);
            missao.setTenantId(cliente.getSchemaNome());

            // 3. Garante a data para o Dashboard e Relatório
            if (missao.getData() == null) {
                missao.setData(new Date());
            }

            // 4. ENVIO PARA O SERVIÇO (O serviço deve garantir o search_path)
            congregacaoServico.salvarMissao(missao);

            // 5. Prepara o comprovante para exibição
            this.comprovanteMissao = missao;
            this.exibirDialogComprovante = true;

            // 6. Limpeza e Reset para o próximo cadastro
            this.missao = new Missao();
            this.membro = new Membro(); // Limpa a seleção anterior

            // 7. Atualiza os totais na tela (Dashboard)
            carregarTotais();

            Mensagem.msg("Missão cadastrada com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao salvar Missão: " + e.getMessage());
        }
    }

    public void encerrarCaixa() {
        try {
            FechamentoDiario fechamento = new FechamentoDiario();
            fechamento.setDataFechamento(new Date());
            fechamento.setHoraFechamento(new Date());
            fechamento.setDescricao("Fechamento diário");

            fechamento.setTotalMissoes(totalMissoes);
            fechamento.setTotalSaidas(totalSaidas);
            fechamento.setTotalEntradas(
                    totalDizimos.add(totalOfertas).add(totalMissoes)
            );
            fechamento.setSaldoFinal(saldoFinal);
            fechamento.setUsuarioResponsavel("ADMIN");
            fechamento.setObservacoes(observacoes);

            fechamento.setCliente(cliente);
            fechamento.setTenantId(cliente.getSchemaNome());

            congregacaoServico.salvarFechamento(fechamento);

            // fecha tudo do dia
            congregacaoServico.fecharMovimentacoesDoDia(new Date(), cliente);
            congregacaoServico.fecharDizimosOfertas(new Date(), cliente);

            // limpa observação
            observacoes = null;

            // recarrega do banco já com fechado = true
            carregarTotais();

            Mensagem.msg("Caixa encerrado com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao encerrar caixa.");
        }
    }

    public void zerarOfertaseDIzimos() {
        try {
            FechamentoDiario fechamento = new FechamentoDiario();
            fechamento.setDataFechamento(new Date());
            fechamento.setHoraFechamento(new Date());
            fechamento.setTotalDizimos(totalDizimos);
            fechamento.setTotalOfertas(totalOfertas);

            fechamento.setCliente(cliente);
            fechamento.setTenantId(cliente.getSchemaNome());

            congregacaoServico.fecharDizimosOfertas(new Date(), cliente);

            totalDizimos = BigDecimal.ZERO;
            totalOfertas = BigDecimal.ZERO;

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao zerar dízimos e ofertas.");
        }
    }

    public void carregarDashboard() {
        Date hoje = new Date();
        // Use o mesmo padrão do carregarTotais
        this.totalDizimos = safe(congregacaoServico.calcularTotalDizimos(hoje, cliente));
        this.totalOfertas = safe(congregacaoServico.calcularTotalOfertas(hoje, cliente));
        this.totalMissoes = safe(congregacaoServico.calcularTotalMissoes(hoje, cliente));
        this.totalSaidas = safe(congregacaoServico.calcularTotalSaidas(hoje, cliente));

        this.saldoFinal = totalDizimos
                .add(totalOfertas)
                .add(totalMissoes)
                .subtract(totalSaidas);
    }

    public void calcularSalarioPastor() {
        if (porcentagem != null) {
            BigDecimal base = totalDizimos.add(totalOfertas);
            salarioPastor = base.multiply(porcentagem)
                    .divide(BigDecimal.valueOf(100));
        } else {
            salarioPastor = BigDecimal.ZERO;
        }
    }

    public void carregarSaidasDoDia() {
        this.saidas = congregacaoServico.buscarSaidasPorData(new Date(), cliente);
    }

    public void confirmarCongregacao() {

        // 🔒 busca garantindo tenant
        Congregacao encontrada = congregacaoServico.buscarPorIdECliente(
                congregacaoSelecionada.getId(), cliente);

        if (encontrada == null) {
            Mensagem.msg("Congregação não encontrada ou não pertence à sua igreja.");
            return;
        }

        this.congregacao = encontrada;

        Mensagem.msg("Congregação selecionada: " + congregacao.getNome());
    }

    public void reativarCongregacao(Congregacao congregacaoLinha) {

        System.out.println("ID recebido para reativar: " + congregacaoLinha.getId());
        System.out.println("Nome recebido para reativar: " + congregacaoLinha.getNome());
        System.out.println("Ativo recebido na linha: " + congregacaoLinha.getAtivo());

        try {
            if (congregacaoLinha == null || congregacaoLinha.getId() == null) {
                Mensagem.msg("Congregação inválida.");
                return;
            }

            Congregacao encontrada = congregacaoServico.buscarPorIdECliente(congregacaoLinha.getId(), cliente);
            
            

            if (encontrada == null) {
                Mensagem.msg("Congregação inválida.");
                return;
            }

            encontrada.setAtivo(true);
            encontrada.setTenantId(cliente.getSchemaNome());

            if (encontrada.getEndereco() != null) {
                encontrada.getEndereco().setTenantId(cliente.getSchemaNome());
            }

            congregacaoServico.atualizar(encontrada);

            congregacoes = congregacaoServico.buscarPorCliente(cliente);
            
            System.out.println("Encontrada no banco? " + (encontrada != null));
            carregarDadosMembros();
            PrimeFaces.current().ajax().update("formCongregacoes:tabela");
            PrimeFaces.current().ajax().update("formCongregacoes:growl");

            for (Congregacao c : congregacoes) {
                if (c.getId().equals(encontrada.getId())) {
                    c.setAtivo(true);
                    break;
                }
            }

            Mensagem.msg("Congregação reativada com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao reativar congregação: " + e.getMessage());
        }
    }

    public void salvarDizimo() {
        try {
            if (dizimo == null) {
                Mensagem.msg("Dízimo inválido.");
                return;
            }

            if (cliente == null || cliente.getId() == null) {
                Mensagem.msg("Cliente não identificado. Faça login novamente.");
                return;
            }

            if (membro == null || membro.getId() == null) {
                Mensagem.msg("Selecione um membro.");
                return;
            }

            // ✅ CORREÇÃO DO ERRO ANTERIOR: Define o tenant_id para o banco não rejeitar
            dizimo.setTenantId(cliente.getSchemaNome());
            dizimo.setClienteId(cliente.getId());

            dizimo.setMembro(membro);
            dizimo.setNome(membro.getNome());

            if (dizimo.getData() == null) {
                dizimo.setData(new Date());
            }

            // Salva no banco
            dizimoServico.salvar(dizimo);

            // ✅ RECARGA DOS TOTAIS: Faz o dashboard atualizar os números
            carregarTotais();

            comprovanteDizimo = dizimo;
            exibirDialogComprovante = true;

            // Limpa para o próximo cadastro
            dizimo = new Dizimo();
            membro = new Membro(); // Limpa o membro selecionado também se desejar

            // Se o método instanciar() apenas cria novos objetos, mantenha-o
            init();

            Mensagem.msg("Dízimo salvo com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao salvar dízimo: " + e.getMessage());
        }
    }

    public void atualizarDados() {
        // 🔐 Garante tenant antes do merge
        congregacao.setCliente(cliente);
        congregacao.setTenantId(cliente.getSchemaNome());

        if (congregacao.getEndereco() != null) {
            congregacao.getEndereco().setCliente(cliente);
            congregacao.getEndereco().setTenantId(cliente.getSchemaNome());
        }
        mostrarBotaoSalvar = false;

        congregacaoServico.atualizar(congregacao);
        init();
        Mensagem.msg("Dados alterados com sucesso!");
    }

    public String redirecionarParaEdicao(Congregacao congregacao) {
        this.congregacao = congregacao;
        return "cadastrarCongregacao.xhtml?faces-redirect=true&visualizar=" + congregacao.getId();
    }

    public void carregarDados() {
        Map<String, String> parametro = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        String visualizar = parametro.get("visualizar");

        if (visualizar != null) {
            mostrarBotaoSalvar = false;
            mostrarBotaoAlterarStatus = true;

            // Chamada ao método find correto
            congregacao = congregacaoServico.find(Long.valueOf(visualizar));
        }
    }

    public void buscarMembro() {
        try {
            if (buscaMembro == null || buscaMembro.trim().isEmpty()) {
                Mensagem.msg("Informe o CPF ou nome para buscar o membro.");
                return;
            }

            List<Membro> encontrados = congregacaoServico.buscarPorNomeECpf(buscaMembro.trim());

            if (encontrados.isEmpty()) {
                membro = new Membro(); // limpa
                Mensagem.msg("Nenhum membro encontrado.");
            } else {
                membro = encontrados.get(0); // pega o primeiro encontrado
                Mensagem.msg("Membro encontrado: " + membro.getNome());
            }

        } catch (Exception e) {
            membro = new Membro();
            Mensagem.msg("Erro ao buscar membro: " + e.getMessage());
        }
    }

    public void prepararFechamento() {
        try {
            if (cliente == null) {
                Mensagem.msg("Cliente não selecionado. Não é possível carregar as saídas.");
                return;
            }

            // Busca todas as saídas do dia para o cliente selecionado
            saidas = congregacaoServico.buscarSaidasPorData(new Date(), cliente);

            Mensagem.msg("Saídas carregadas com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao carregar saídas: " + e.getMessage());
        }
    }

    public boolean bloqueadoParaCadastro() {
        LocalTime agora = LocalTime.now();
        return agora.isAfter(LocalTime.MIDNIGHT) && agora.isBefore(LocalTime.of(8, 0));
    }

    public void cadastroOferta() {

        if (congregacao == null || congregacao.getId() == null) {
            Mensagem.msg("É necessário selecionar uma congregação antes de salvar a oferta.");
            return;
        }

        if (oferta == null) {
            oferta = new Ofertas();
        }

        try {
            // 🔒 VÍNCULOS MULTI-TENANT (OBRIGATÓRIO)
            oferta.setCongregacao(congregacao);
            oferta.setCliente(cliente);
            oferta.setTenantId(cliente.getSchemaNome());

            // 🔒 CONTROLE PADRÃO
            if (oferta.getData() == null) {
                oferta.setData(new Date());
            }

            oferta.setFechado(false);

            congregacaoServico.salvarOferta(oferta);

            oferta = new Ofertas();
            carregarTotais();

            Mensagem.msg("Oferta cadastrada com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao salvar Oferta: " + e.getMessage());
        }
    }

    public void buscarPorCongregacao() {
        congregacoes = congregacaoServico.buscarPorCongregacao(termoBusca);

        if (congregacoes != null && !congregacoes.isEmpty()) {
            congregacao = congregacoes.get(0); // define a congregação principal
        } else {
            congregacao = new Congregacao(); // limpa o campo se não encontrar
            Mensagem.msg("Nenhuma congregação encontrada.");
        }
    }

    public void buscarIgreja() {
        try {
            if (termoBusca == null || termoBusca.trim().isEmpty()) {
                Mensagem.msg("Informe o nome da congregação.");
                return;
            }

            List<Congregacao> encontrados = congregacaoServico.findByName(termoBusca.trim());

            if (encontrados.isEmpty()) {
                congregacao = new Congregacao(); // limpa
                Mensagem.msg("Nenhuma congregação encontrada.");
            } else {
                congregacao = encontrados.get(0); // pega o primeiro encontrado
                Mensagem.msg("congregacao encontrada: " + congregacao.getNome());
            }

        } catch (Exception e) {
            congregacao = new Congregacao();
            Mensagem.msg("Erro ao buscar congregaco: " + e.getMessage());
        }
    }

    public void excluirCongregacao(Congregacao congregacaoLinha) {
        try {
            if (congregacaoLinha == null || congregacaoLinha.getId() == null) {
                Mensagem.msg("Congregação inválida.");
                return;
            }

            Congregacao encontrada = congregacaoServico.buscarPorIdECliente(congregacaoLinha.getId(), cliente);

            if (encontrada == null) {
                Mensagem.msg("Congregação inválida.");
                return;
            }

            encontrada.setAtivo(false);
            encontrada.setTenantId(cliente.getSchemaNome());

            if (encontrada.getEndereco() != null) {
                encontrada.getEndereco().setTenantId(cliente.getSchemaNome());
            }

            congregacaoServico.atualizar(encontrada);

            congregacoes = congregacaoServico.buscarPorCliente(cliente);
            carregarDadosMembros();
            PrimeFaces.current().ajax().update("formCongregacoes:tabela");
            PrimeFaces.current().ajax().update("formCongregacoes:growl");
            for (Congregacao c : congregacoes) {
                if (c.getId().equals(encontrada.getId())) {
                    c.setAtivo(false);
                    break;
                }
            }

            Mensagem.msg("Congregação excluída com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao excluir congregação: " + e.getMessage());
        }
    }

    public void pesquisarCongregacoesExcluidas() {
        congregacoes = congregacaoServico.buscarInativas();
    }

    public void abrirRelatorioEmNovaAba() {
        try {
            if (tipoRelatorio == null || dataInicio == null || dataFim == null) {
                Mensagem.msg("Selecione o tipo de relatório e as datas.");
                return;
            }

            Object tenantObj = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .get("tenant");

            String tenant = tenantObj != null ? tenantObj.toString() : null;

            if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
                Mensagem.msg("Tenant não identificado. Faça login novamente.");
                return;
            }

            String context = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestContextPath();

            String tipo = URLEncoder.encode(tipoRelatorio, StandardCharsets.UTF_8);
            String inicio = String.valueOf(dataInicio.getTime());
            String fim = String.valueOf(dataFim.getTime());

            String url = context + "/relatorio/Relatorio?tipo=" + tipo
                    + "&dataInicio=" + inicio
                    + "&dataFim=" + fim;

            if (congregacaoSelecionada != null && congregacaoSelecionada.getId() != null) {
                url += "&congregacaoId=" + congregacaoSelecionada.getId()
                        + "&nomeCongregacao=" + URLEncoder.encode(
                                congregacaoSelecionada.getNome() == null ? "" : congregacaoSelecionada.getNome(),
                                StandardCharsets.UTF_8
                        );
            }

            PrimeFaces.current().executeScript("window.open('" + url + "','_blank')");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao abrir relatório: " + e.getMessage());
        }
    }

    public void gerarRelatorioDialog(Congregacao congregacao) {
        this.congregacaoSelecionada = congregacao;
        this.tipoRelatorio = null;
        this.dataInicio = null;
        this.dataFim = null;
        PrimeFaces.current().executeScript("PF('dialogRelatorio').show()");
    }

    public void abrirComprovanteDizimoEmNovaAba() {
        if (comprovanteDizimo == null || comprovanteDizimo.getId() == null) {
            Mensagem.msg("Nenhum comprovante disponível.");
            return;
        }
        try {
            String context = FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath();
            String url = context + "/relatorio/comprovanteMissao?id=" + comprovanteDizimo.getId();
            PrimeFaces.current().executeScript("window.open('" + url + "','_blank')");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao abrir comprovante: " + e.getMessage());
        }
    }

    public void imprimirComprovanteMissao() {
        try {
            if (comprovanteMissao == null || comprovanteMissao.getMembro() == null) {
                throw new IllegalStateException("Comprovante de Missão não está preenchido.");
            }

            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("nome", comprovanteMissao.getMembro().getNome());
            parametros.put("valor", comprovanteMissao.getValor());
            parametros.put("data", comprovanteMissao.getData());

            InputStream logoStream = getClass().getResourceAsStream("/relatorios/logo.jpg");
            if (logoStream != null) {
                BufferedImage logo = ImageIO.read(logoStream);
                parametros.put("logo", logo);
            } else {

            }

//            InputStream relatorioStream = externalContext.getResourceAsStream("/WEB-INF/cupoms/ComprovanteMissao.jasper");
            InputStream relatorioStream = getClass().getResourceAsStream("/relatorios/ComprovanteMissao.jasper");
            if (relatorioStream == null) {
                throw new FileNotFoundException("Relatório 'ComprovanteMissao.jasper' não encontrado em /resources/relatorios/");
            }
            byte[] pdf = jasperRelatorio.gerarRelatorioPDF(relatorioStream, parametros);

            HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=comprovante.pdf");
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
            response.getOutputStream().flush();

            facesContext.responseComplete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void imprimirComprovanteDizimo() {
        try {
            if (comprovanteDizimo == null || comprovanteDizimo.getMembro() == null) {
                Mensagem.msg("Comprovante inválido.");
                return;
            }

            // 🔒 VALIDA TENANT PELO tenantId (FORMA CORRETA)
            if (!comprovanteDizimo.getTenantId().equals(cliente.getSchemaNome())) {
                Mensagem.msg("Este comprovante não pertence à sua igreja.");
                return;
            }

            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("nome", comprovanteDizimo.getMembro().getNome());
            parametros.put("valor", comprovanteDizimo.getValor());
            parametros.put("data", comprovanteDizimo.getData());

            InputStream logoStream = getClass().getResourceAsStream("/relatorios/logo.jpg");
            if (logoStream != null) {
                BufferedImage logo = ImageIO.read(logoStream);
                parametros.put("logo", logo);
            }

            InputStream relatorioStream
                    = getClass().getResourceAsStream("/relatorios/Dizimos1.jasper");

            byte[] pdf = jasperRelatorio.gerarRelatorioPDF(relatorioStream, parametros);

            HttpServletResponse response
                    = (HttpServletResponse) externalContext.getResponse();

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=comprovante_dizimo.pdf");
            response.setContentLength(pdf.length);

            response.getOutputStream().write(pdf);
            response.getOutputStream().flush();

            facesContext.responseComplete();

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao gerar comprovante: " + e.getMessage());
        }
    }

    public void limparFiltroCongregacao() {
        congregacaoIdFiltro = null;
        congregacoes = congregacaoServico.buscarPorCliente(cliente);
        carregarDadosMembros();
    }

    public void pesquisarcongregacao() {
        try {
            if (congregacaoIdFiltro == null) {
                congregacoes = congregacaoServico.buscarPorCliente(cliente);
                carregarDadosMembros();
                Mensagem.msg("Selecione uma congregação para filtrar.");
                return;
            }

            Congregacao encontrada = congregacaoServico.buscarPorIdECliente(congregacaoIdFiltro, cliente);

            if (encontrada == null) {
                congregacoes = new ArrayList<>();
                Mensagem.msg("Nenhuma congregação encontrada.");
                return;
            }

            congregacoes = new ArrayList<>();
            congregacoes.add(encontrada);

            mapaQtdMembros.clear();
            Long qtd = membroServico.contarMembrosPorCongregacao(encontrada);
            mapaQtdMembros.put(encontrada.getId(), qtd);
            totalGeralMembros = qtd;

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao buscar congregação: " + e.getMessage());
        }
    }

    public String irParaFechamento() {
        // se quiser limpar dados, fazer lógica, etc, pode colocar aqui
        return "/paginas/fechamento.xhtml?faces-redirect=true";
    }

    public CongregacaoServico getCongregacaoServico() {
        return congregacaoServico;
    }

    public void setCongregacaoServico(CongregacaoServico congregacaoServico) {
        this.congregacaoServico = congregacaoServico;
    }

    public Congregacao getCongregacao() {
        return congregacao;
    }

    public void setCongregacao(Congregacao congregacao) {
        this.congregacao = congregacao;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public List<Congregacao> getCongregacoes() {
        return congregacoes;
    }

    public void setCongregacoes(List<Congregacao> congregacoes) {
        this.congregacoes = congregacoes;
    }

    public Membro getMembro() {
        return membro;
    }

    public void setMembro(Membro membro) {
        this.membro = membro;
    }

    public List<Membro> getMembros() {
        return membros;
    }

    public void setMembros(List<Membro> membros) {
        this.membros = membros;
    }

    public Ofertas getOferta() {
        return oferta;
    }

    public void setOferta(Ofertas oferta) {
        this.oferta = oferta;
    }

    public List<Ofertas> getOfertas() {
        return ofertas;
    }

    public void setOfertas(List<Ofertas> ofertas) {
        this.ofertas = ofertas;
    }

    public Missao getMissao() {
        return missao;
    }

    public void setMissao(Missao missao) {
        this.missao = missao;
    }

    public List<Missao> getMissoes() {
        return missoes;
    }

    public void setMissoes(List<Missao> missoes) {
        this.missoes = missoes;
    }

    public Saida getSaida() {
        return saida;
    }

    public void setSaida(Saida saida) {
        this.saida = saida;
    }

    public List<Saida> getSaidas() {
        return saidas;
    }

    public void setSaidas(List<Saida> saidas) {
        this.saidas = saidas;
    }

    public FechamentoDiario getFechamento() {
        return fechamento;
    }

    public void setFechamento(FechamentoDiario fechamento) {
        this.fechamento = fechamento;
    }

    public BigDecimal getTotalDizimos() {
        return totalDizimos;
    }

    public void setTotalDizimos(BigDecimal totalDizimos) {
        this.totalDizimos = totalDizimos;
    }

    public BigDecimal getTotalOfertas() {
        return totalOfertas;
    }

    public void setTotalOfertas(BigDecimal totalOfertas) {
        this.totalOfertas = totalOfertas;
    }

    public BigDecimal getTotalMissoes() {
        return totalMissoes;
    }

    public void setTotalMissoes(BigDecimal totalMissoes) {
        this.totalMissoes = totalMissoes;
    }

    public BigDecimal getTotalSaidas() {
        return totalSaidas;
    }

    public void setTotalSaidas(BigDecimal totalSaidas) {
        this.totalSaidas = totalSaidas;
    }

    public BigDecimal getSaldoFinal() {
        return saldoFinal;
    }

    public void setSaldoFinal(BigDecimal saldoFinal) {
        this.saldoFinal = saldoFinal;
    }

    public String getTermoBusca() {
        return termoBusca;
    }

    public void setTermoBusca(String termoBusca) {
        this.termoBusca = termoBusca;
    }

    public String getBuscaMembro() {
        return buscaMembro;
    }

    public void setBuscaMembro(String buscaMembro) {
        this.buscaMembro = buscaMembro;
    }

    public boolean isMostrarBotaoSalvar() {
        return mostrarBotaoSalvar;
    }

    public void setMostrarBotaoSalvar(boolean mostrarBotaoSalvar) {
        this.mostrarBotaoSalvar = mostrarBotaoSalvar;
    }

    public boolean isMostrarBotaoAlterarStatus() {
        return mostrarBotaoAlterarStatus;
    }

    public void setMostrarBotaoAlterarStatus(boolean mostrarBotaoAlterarStatus) {
        this.mostrarBotaoAlterarStatus = mostrarBotaoAlterarStatus;
    }

    public Dizimo getComprovanteDizimo() {
        return comprovanteDizimo;
    }

    public void setComprovanteDizimo(Dizimo comprovanteDizimo) {
        this.comprovanteDizimo = comprovanteDizimo;
    }

    public Congregacao getCongregacaoSelecionada() {
        return congregacaoSelecionada;
    }

    public void setCongregacaoSelecionada(Congregacao congregacaoSelecionada) {
        this.congregacaoSelecionada = congregacaoSelecionada;
    }

    public String getTipoRelatorio() {
        return tipoRelatorio;
    }

    public void setTipoRelatorio(String tipoRelatorio) {
        this.tipoRelatorio = tipoRelatorio;
    }

    public Date getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(Date dataInicio) {
        this.dataInicio = dataInicio;
    }

    public Date getDataFim() {
        return dataFim;
    }

    public void setDataFim(Date dataFim) {
        this.dataFim = dataFim;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public BigDecimal getPorcentagem() {
        return porcentagem;
    }

    public void setPorcentagem(BigDecimal porcentagem) {
        this.porcentagem = porcentagem;
    }

    public BigDecimal getSalarioPastor() {
        return salarioPastor;
    }

    public void setSalarioPastor(BigDecimal salarioPastor) {
        this.salarioPastor = salarioPastor;
    }

    public double getTotalDizimo() {
        return totalDizimo;
    }

    public void setTotalDizimo(double totalDizimo) {
        this.totalDizimo = totalDizimo;
    }

    public double getTotalOferta() {
        return totalOferta;
    }

    public void setTotalOferta(double totalOferta) {
        this.totalOferta = totalOferta;
    }

    public double getTotalMissao() {
        return totalMissao;
    }

    public void setTotalMissao(double totalMissao) {
        this.totalMissao = totalMissao;
    }

    public double getTotalSaida() {
        return totalSaida;
    }

    public void setTotalSaida(double totalSaida) {
        this.totalSaida = totalSaida;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public Missao getComprovanteMissao() {
        return comprovanteMissao;
    }

    public void setComprovanteMissao(Missao comprovanteMissao) {
        this.comprovanteMissao = comprovanteMissao;
    }

    public boolean isExibirDialogComprovante() {
        return exibirDialogComprovante;
    }

    public void setExibirDialogComprovante(boolean exibirDialogComprovante) {
        this.exibirDialogComprovante = exibirDialogComprovante;
    }

    public JasperRelatorio getJasperRelatorio() {
        return jasperRelatorio;
    }

    public void setJasperRelatorio(JasperRelatorio jasperRelatorio) {
        this.jasperRelatorio = jasperRelatorio;
    }

    public List<Estado> getEstados() {
        return estados;
    }

    public void setEstados(List<Estado> estados) {
        this.estados = estados;
    }

    public ClienteIgreja getCliente() {
        return cliente;
    }

    public void setCliente(ClienteIgreja cliente) {
        this.cliente = cliente;
    }

    public DizimoServico getDizimoServico() {
        return dizimoServico;
    }

    public void setDizimoServico(DizimoServico dizimoServico) {
        this.dizimoServico = dizimoServico;
    }

    public Dizimo getDizimo() {
        return dizimo;
    }

    public void setDizimo(Dizimo dizimo) {
        this.dizimo = dizimo;
    }

    public List<Dizimo> getDizimos() {
        return dizimos;
    }

    public void setDizimos(List<Dizimo> dizimos) {
        this.dizimos = dizimos;
    }

    public Map<Long, Long> getMapaQtdMembros() {
        return mapaQtdMembros;
    }

    public void setMapaQtdMembros(Map<Long, Long> mapaQtdMembros) {
        this.mapaQtdMembros = mapaQtdMembros;
    }

    public Long getTotalGeralMembros() {
        return totalGeralMembros;
    }

    public void setTotalGeralMembros(Long totalGeralMembros) {
        this.totalGeralMembros = totalGeralMembros;
    }

    public MembroServico getMembroServico() {
        return membroServico;
    }

    public void setMembroServico(MembroServico membroServico) {
        this.membroServico = membroServico;
    }

    public Long getCongregacaoIdFiltro() {
        return congregacaoIdFiltro;
    }

    public void setCongregacaoIdFiltro(Long congregacaoIdFiltro) {
        this.congregacaoIdFiltro = congregacaoIdFiltro;
    }

}
