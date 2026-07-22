package congregare.membro.controlador;

import congregare.congregare.utilitarios.ClassesEbd;
import congregare.congregare.utilitarios.EstadoCivil;
import congregare.congregare.utilitarios.Genero;
import congregare.congregare.utilitarios.MembroServico;
import congregare.congregare.utilitarios.Mensagem;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import aluno.congregare.pricipal.Aluno;
import aluno.congregare.pricipal.Classe;
import pricipal.pessoa.pessoa.Dizimo;
import pricipal.pessoa.pessoa.Endereco;
import pricipal.pessoa.pessoa.Membro;
import aluno.congregare.pricipal.Professor;
import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.dto.ViaCepResponse;
import com.br.congregare.multitenati.TenantContext;
import congregare.congregare.utilitarios.CongregacaoServico;
import congregare.congregare.utilitarios.DizimoServico;
import congregare.congregare.utilitarios.JasperRelatorio;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import membro.membro.generico.CepServico;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import org.primefaces.PrimeFaces;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;
import pricipal.pessoa.pessoa.Congregacao;

/**
 *
 * @author atdan
 */
@Named
@ViewScoped
public class ManagerMembro implements Serializable {

    @EJB
    MembroServico salvarmembro;

    @EJB
    private DizimoServico dizimoservico;

    @EJB
    private JasperRelatorio jasperRelatorio;

    @EJB
    CongregacaoServico congregacaoServico;

    @EJB
    private CepServico cepServico;

    @Inject
    private DashBoradManagerCongregacao dashBoradManagerCongregacao;

    private Membro membro;
    private Membro membroselecionado;
    private Endereco endereco;
    private Dizimo dizimo;
    private Dizimo dizimoSelecionado;
    private List<Dizimo> dizimos;
    private List<Genero> generos;
    private List<EstadoCivil> estadosCivis;
    private List<ClassesEbd> classes;
    private List<Professor> professores;
    private List<Membro> membros;
    private String nome;
    private Date dataInicio;
    private Date dataFim;
    private Double valorTotal;
    private Long membroId;
    private Classe classe;
    private Professor professor;
    private Aluno aluno;
    private ClienteIgreja cliente;
    private Long clienteId;

    private List<Congregacao> congregacoes;

    private Long idSelecionado;

    private String termoBusca;

    private StreamedContent previewImagem;

    private String previewBase64;

    // opcional (se quiser guardar caminho/URL de imagem; sua entidade ainda não tem esse campo)
    private String imagemPath;

    private Congregacao congregacaoSelecionada;

    private Part foto;

    private String nomeArquivo;

    private Dizimo comprovanteDizimo;
    private boolean exibirDialogComprovante = false;

    private boolean mostrarBotaoAlterarStatus = false;

    private boolean mostrarBotaoSalvar = true;

    public boolean isMostrarBotaoAlterarStatus() {
        return mostrarBotaoAlterarStatus;
    }

    public boolean isMostrarBotaoSalvar() {
        return mostrarBotaoSalvar;
    }

    public void setMostrarBotaoSalvar(boolean mostrarBotaoSalvar) {
        this.mostrarBotaoSalvar = mostrarBotaoSalvar;
    }

    public void setMostrarBotaoAlterarStatus(boolean mostrarBotaoAlterarStatus) {
        this.mostrarBotaoAlterarStatus = mostrarBotaoAlterarStatus;
    }

    public ManagerMembro() {
        generos = Arrays.asList(Genero.values());
        estadosCivis = Arrays.asList(EstadoCivil.values());
        classes = Arrays.asList(ClassesEbd.values());
    }

    
    @PostConstruct
public void instanciar() {
    // 1. Limpeza e Inicialização Padrão das Variáveis de Imagem
    this.previewBase64 = null;
    this.previewImagem = null;

    // 2. Captura o parâmetro "visualizar" vindo da URL (caso seja Redirecionamento para Edição)
    String idParam = FacesContext.getCurrentInstance()
            .getExternalContext()
            .getRequestParameterMap()
            .get("visualizar");

    if (idParam != null && !idParam.isBlank()) {
        try {
            Long idMembro = Long.parseLong(idParam);
            // Busca o membro completo do banco de dados
            this.membro = salvarmembro.find(idMembro); 
            
            if (this.membro != null) {
                // Carrega o endereço associado para evitar erros de campos nulos na tela
                if (this.membro.getEndereco() != null) {
                    this.endereco = this.membro.getEndereco();
                } else {
                    this.endereco = new Endereco();
                    this.membro.setEndereco(this.endereco);
                }
                
                // Carrega o preview em Base64 se o membro já tiver foto salva
                carregarPreviewDaFotoSalva();
                
                // 🔥 SOLUÇÃO: Força o outro Bean a carregar a Igreja correta para a tela mostrar o nome
                if (this.membro.getCongregacao() != null && dashBoradManagerCongregacao != null) {
                    dashBoradManagerCongregacao.setCongregacaoSelecionada(this.membro.getCongregacao());
                }
            } else {
                // Fallback de segurança se o ID não for encontrado no banco
                membro = new Membro();
                endereco = new Endereco();
                membro.setEndereco(endereco);
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro ao converter ID do membro vindo da URL: " + e.getMessage());
            membro = new Membro();
            endereco = new Endereco();
            membro.setEndereco(endereco);
        }
    } else {
        // Fluxo padrão: Novo cadastro limpo do zero
        membro = new Membro();
        endereco = new Endereco();
        membro.setEndereco(endereco);
    }

    // 3. Sua Lógica Original de Sessão (Garante Tenant)
    Object clienteSessao = FacesContext.getCurrentInstance()
            .getExternalContext()
            .getSessionMap()
            .get("clienteLogado");

    if (clienteSessao instanceof ClienteIgreja) {
        cliente = (ClienteIgreja) clienteSessao;
        clienteId = cliente.getId();
    } else {
        cliente = null;
        clienteId = null;
        System.out.println("WARN: clienteLogado não encontrado na sessão.");
    }

    // 4. Inicialização de Listas e Dízimos
    membros = new ArrayList<>();
    dizimo = new Dizimo();
    dizimos = new ArrayList<>();
    dizimo.setData(new Date());

    if (cliente != null) {
        dizimo.setClienteId(cliente.getId());
        dizimo.setTenantId(cliente.getSchemaNome());
    }

    // 5. Carregamento de dados adicionais
    try {
        carregarDados3();
        carregarDadosDizimos();
    } catch (Exception e) {
        e.printStackTrace();
        System.out.println("Erro ao carregar dados iniciais do ManagerMembro: " + e.getMessage());
    }
}

    
//public void instanciar() {
//    membro = new Membro();
//    endereco = new Endereco();
//    membro.setEndereco(endereco);
//
//    // 🔥 LIMPA OS PREVIEWS DA TELA PARA A IMAGEM SUMIR
//    this.previewBase64 = null;
//    this.previewImagem = null;
//
//    Object clienteSessao = FacesContext.getCurrentInstance()
//            .getExternalContext()
//            .getSessionMap()
//            .get("clienteLogado");
//
//    if (clienteSessao instanceof ClienteIgreja) {
//        cliente = (ClienteIgreja) clienteSessao;
//        clienteId = cliente.getId();
//    } else {
//        cliente = null;
//        clienteId = null;
//        System.out.println("WARN: clienteLogado não encontrado na sessão.");
//    }
//
//    membros = new ArrayList<>();
//    dizimo = new Dizimo();
//    dizimos = new ArrayList<>();
//    dizimo.setData(new Date());
//
//    if (cliente != null) {
//        dizimo.setClienteId(cliente.getId());
//        dizimo.setTenantId(cliente.getSchemaNome());
//    }
//
//    try {
//        carregarDados3();
//        carregarDadosDizimos();
//    } catch (Exception e) {
//        e.printStackTrace();
//        System.out.println("Erro ao carregar dados iniciais do ManagerMembro: " + e.getMessage());
//    }
//}

  

    private void salvarFotoNoBanco() throws IOException {
      if (membro != null && membro.getFoto() != null && membro.getFoto().length > 0) {
        membro.setFoto(membro.getFoto());
    }
    }
    
    public void uploadImagem(FileUploadEvent event) {
    try {
        if (membro == null) {
            membro = new Membro();
        }

        UploadedFile file = event.getFile();
        if (file == null) {
            addMsg(FacesMessage.SEVERITY_WARN, "Atenção", "Nenhum arquivo recebido.");
            return;
        }

        byte[] conteudoImagem = file.getContent();
        if (conteudoImagem == null || conteudoImagem.length == 0) {
            addMsg(FacesMessage.SEVERITY_WARN, "Atenção", "Arquivo vazio.");
            return;
        }

        // Grava DIRETO no campo que vai para o banco
        membro.setFoto(conteudoImagem);

        String mime = file.getContentType();
        if (mime == null || mime.isBlank()) {
            mime = "image/jpeg";
        }

        // Atualiza os componentes de preview da tela
        previewBase64 = "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(conteudoImagem);
        previewImagem = DefaultStreamedContent.builder()
                .contentType(mime)
                .name(file.getFileName())
                .stream(() -> new ByteArrayInputStream(conteudoImagem))
                .build();

        addMsg(FacesMessage.SEVERITY_INFO, "OK", "Foto carregada. Agora clique em SALVAR.");
        Mensagem.msg("Upload realizado com sucesso.");
        
    } catch (Exception e) {
        e.printStackTrace();
        addMsg(FacesMessage.SEVERITY_ERROR, "Erro", "Falha no upload: " + e.getMessage());
    }
}


//    public void uploadImagem(FileUploadEvent event) {
//
//        try {
//            if (membro == null) {
//                membro = new Membro();
//            }
//
//            UploadedFile file = event.getFile();
//            if (file == null) {
//                addMsg(FacesMessage.SEVERITY_WARN, "Atenção", "Nenhum arquivo recebido.");
//                return;
//            }
//
//            byte[] conteudoImagem = file.getContent();
//
//            if (conteudoImagem == null || conteudoImagem.length == 0) {
//                addMsg(FacesMessage.SEVERITY_WARN, "Atenção", "Arquivo vazio.");
//                return;
//            }
//
//            // grava DIRETO no campo que vai para o banco
//            membro.setFoto(conteudoImagem);
//
//            // opcional, se quiser continuar usando esses metadados
////        membro.setImagemContentType(file.getContentType());
////        membro.setImagemNome(file.getFileName());
//            String mime = file.getContentType();
//            if (mime == null || mime.isBlank()) {
//                mime = "image/jpeg";
//            }
//
//            previewBase64 = "data:" + mime + ";base64,"
//                    + Base64.getEncoder().encodeToString(conteudoImagem);
//
//            previewImagem = DefaultStreamedContent.builder()
//                    .contentType(mime)
//                    .name(file.getFileName())
//                    .stream(() -> new ByteArrayInputStream(conteudoImagem))
//                    .build();
//
//            addMsg(FacesMessage.SEVERITY_INFO, "OK", "Foto carregada. Agora clique em SALVAR.");
//            Mensagem.msg("Upload realizado com sucesso.");
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            addMsg(FacesMessage.SEVERITY_ERROR, "Erro", "Falha no upload: " + e.getMessage());
//        }
//    }
//
    private void addMsg(FacesMessage.Severity sev, String titulo, String detalhe) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, titulo, detalhe));
    }

    public void salvarMembrocomEndereco() {
        try {
            if (cliente == null) {
                Mensagem.msg("Erro: cliente não identificado.");
                return;
            }

            if (dashBoradManagerCongregacao == null
                    || dashBoradManagerCongregacao.getCongregacaoSelecionada() == null
                    || dashBoradManagerCongregacao.getCongregacaoSelecionada().getId() == null) {
                Mensagem.msg("Selecione uma congregação.");
                return;
            }

            Congregacao congregacaoGerenciada = congregacaoServico.find(
                    dashBoradManagerCongregacao.getCongregacaoSelecionada().getId()
            );

            if (congregacaoGerenciada == null) {
                Mensagem.msg("Congregação não encontrada.");
                return;
            }

            membro.setCliente(cliente);
            membro.setTenantId(cliente.getSchemaNome());
            membro.setCongregacao(congregacaoGerenciada);

            if (membro.getEndereco() != null) {
                membro.getEndereco().setTenantId(cliente.getSchemaNome());
                membro.getEndereco().setCliente(cliente);
            }

            salvarFotoNoBanco();

            salvarmembro.salvarMembrocomEndereco(membro);

            instanciar();
            Mensagem.msg("Membro e Endereço salvos com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao salvar: " + e.getMessage());
        }
    }

    private void carregarPreviewDaFotoSalva() {
        try {
            previewBase64 = null;

            if (membro != null && membro.getFoto() != null && membro.getFoto().length > 0) {
                previewBase64 = "data:image/jpeg;base64,"
                        + Base64.getEncoder().encodeToString(membro.getFoto());
            }
        } catch (Exception e) {
            e.printStackTrace();
            previewBase64 = null;
        }
    }

    public void buscarEnderecoPorCep() {

        try {
            if (membro == null || endereco.getCep() == null || endereco.getCep().isBlank()) {
                return;
            }

            String cepLimpo = endereco.getCep().replaceAll("\\D", "");
            if (cepLimpo.length() != 8) {
                adicionarMensagem("CEP inválido. Digite os 8 números.");
                return;
            }

            ViaCepResponse resposta = cepServico.buscarPorCep(cepLimpo);

            if (resposta == null) {
                adicionarMensagem("Não foi possível consultar o CEP.");
                return;
            }

            if (resposta.isErro()) {
                adicionarMensagem("CEP não encontrado.");
                return;
            }

            endereco.setCep(resposta.getCep());
            endereco.setLogradou(resposta.getLogradouro());
            endereco.setBairro(resposta.getBairro());
            endereco.setCidade(resposta.getLocalidade());
            endereco.setEstado(resposta.getUf());

        } catch (Exception e) {
            e.printStackTrace();
            adicionarMensagem("Erro ao buscar endereço pelo CEP.");
        }
    }

    private void adicionarMensagem(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", texto));
    }

    public Membro getMembro() {
        return membro;
    }

    public void setMembro(Membro membro) {
        this.membro = membro;
    }

    public void pesquisarPorNome() {

        // Valida se o nome foi informado
        if (nome == null || nome.trim().isEmpty()) {
            Mensagem.msg("Por favor, insira um nome para pesquisa.");
            return;
        }
        membros = (List<Membro>) salvarmembro.findMembrosComSomaDizimosPorNomeOuCpf(nome);

        // Verifica se não encontrou nenhum membro
        if (membros == null || membros.isEmpty()) {
            Mensagem.msg("Nenhum membro encontrado com o nome informado.");
            return;
        }
        // Filtra membros ativos
        this.membros = membros.stream()
                .filter(Membro::getAtivo)
                .collect(Collectors.toList());

        // Verifica se todos os membros encontrados estão inativos
        if (this.membros.isEmpty()) {
            Mensagem.msg("Nenhum membro ativo encontrado com o nome informado.");
        } else {
            Mensagem.msg("Membros encontrados: " + this.membros.size());
        }
    }

//    public void selecionarMembro(Membro membroSelecionado) {
//
//    if (membroSelecionado == null || membroSelecionado.getId() == null) {
//        Mensagem.msg("Membro inválido.");
//        return;
//    }
//
//    // 🔒 Garante que o membro pertence ao cliente atual
//    if (!membroSelecionado.getCliente().equals(cliente)) {
//        Mensagem.msg("Este membro não pertence à sua igreja.");
//        return;
//    }
//
//    this.membro = membroSelecionado;
//    this.membroId = membroSelecionado.getId();
//
//    // 🔥 Busca dízimos corretamente pelo membro + cliente
//    this.dizimos = salvarmembro.buscarDizimosPorMembroECliente(
//            membroSelecionado.getId(), cliente
//    );
//}
    public void selecionarMembro(Membro membroSelecionado) {
        try {
            if (membroSelecionado == null || membroSelecionado.getId() == null) {
                Mensagem.msg("Membro inválido.");
                return;
            }

            Membro membroBanco = salvarmembro.buscarPorId(membroSelecionado.getId());

            if (membroBanco == null) {
                Mensagem.msg("Membro não encontrado.");
                return;
            }

            if (membroBanco.getCliente() == null
                    || !membroBanco.getCliente().getId().equals(cliente.getId())) {
                Mensagem.msg("Este membro não pertence à sua igreja.");
                return;
            }

            this.membro = membroBanco;
            this.membroId = membroBanco.getId();

            System.out.println("=== MEMBRO SELECIONADO ===");
            System.out.println("ID: " + membro.getId());
            System.out.println("Nome: " + membro.getNome());
            System.out.println("Foto bytes: "
                    + (membro.getFoto() != null ? membro.getFoto().length : "NULL"));

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao selecionar membro: " + e.getMessage());
        }
    }

    public void buscarMembro() {
        try {
            if (termoBusca == null || termoBusca.trim().isEmpty()) {
                Mensagem.msg("Informe o CPF ou nome para buscar o membro.");
                return;
            }

            String termo = termoBusca.trim();
            boolean ehCpf = termo.matches("\\d{11}");

            // Valida CPF
            if (ehCpf && !validaCPF(termo)) {
                Mensagem.msg("CPF inválido.");
                return;
            }

            // 🔥 Busca segura por tenant
            List<Membro> encontrados
                    = salvarmembro.buscarPorNomeOuCpfECliente(termo, cliente);

            if (encontrados == null || encontrados.isEmpty()) {
                membro = new Membro();
                Mensagem.msg(ehCpf ? "CPF não cadastrado." : "Nenhum membro encontrado.");
                return;
            }

            // ✔ Seleciona o primeiro
            membro = encontrados.get(0);
            membros = encontrados;

            Mensagem.msg("Membro encontrado: " + membro.getNome());

        } catch (Exception e) {
            e.printStackTrace();
            membro = new Membro();
            membros = new ArrayList<>();
            Mensagem.msg("Erro ao buscar membro: " + e.getMessage());
        }
    }

    public void pesquisarmembro() {
        try {
            if (termoBusca == null || termoBusca.trim().isEmpty()) {
                Mensagem.msg("Informe o CPF ou nome para buscar o membro.");
                return;
            }

            String termo = termoBusca.trim();
            boolean ehCpf = termo.matches("\\d{11}");

            // Se for CPF, validar
            if (ehCpf && !validaCPF(termo)) {
                Mensagem.msg("CPF inválido.");
                return;
            }

            // 🔥 BUSCA CORRETA: TERMO + CLIENTE (TENANT)
            List<Membro> encontrados
                    = salvarmembro.buscarPorNomeOuCpfECliente(termo, cliente);

            if (encontrados == null || encontrados.isEmpty()) {
                membro = new Membro();
                membros = new ArrayList<>();

                if (ehCpf) {
                    Mensagem.msg("CPF não cadastrado.");
                } else {
                    Mensagem.msg("Nenhum membro encontrado.");
                }
                return;
            }

            // ✔ Resultado encontrado
            membros = encontrados;
            membro = encontrados.get(0);

            Mensagem.msg("Membro(s) encontrado(s): " + membros.size());

        } catch (Exception e) {
            e.printStackTrace();
            membro = new Membro();
            membros = new ArrayList<>();
            Mensagem.msg("Erro ao buscar membro: " + e.getMessage());
        }
    }

    public static boolean validaCPF(String cpf) {

        if (cpf == null) {
            return false;
        }

        // 🔥 REMOVE TUDO QUE NÃO FOR NÚMERO
        cpf = cpf.replaceAll("\\D", "");

        // Agora sim valida
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            int soma = 0;
            int peso = 10;

            for (int i = 0; i < 9; i++) {
                int num = cpf.charAt(i) - '0';
                soma += num * peso--;
            }

            int dig1 = 11 - (soma % 11);
            dig1 = (dig1 > 9) ? 0 : dig1;

            soma = 0;
            peso = 11;

            for (int i = 0; i < 10; i++) {
                int num = cpf.charAt(i) - '0';
                soma += num * peso--;
            }

            int dig2 = 11 - (soma % 11);
            dig2 = (dig2 > 9) ? 0 : dig2;

            return cpf.charAt(9) == (char) (dig1 + '0')
                    && cpf.charAt(10) == (char) (dig2 + '0');

        } catch (Exception e) {
            return false;
        }
    }

    public void gerarCarteirinha(Membro membro) {
        try {
            if (membro == null || membro.getId() == null) {
                Mensagem.msg("Membro inválido.");
                return;
            }

            // 🔒 VALIDA TENANT
            if (!membro.getCliente().equals(cliente)) {
                Mensagem.msg("Este membro não pertence à sua igreja.");
                return;
            }

            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();

            Map<String, Object> parametros = new HashMap<>();

            parametros.put("nome", membro.getNome());
            parametros.put("cpf", membro.getCpf());
            parametros.put("nomeMae", membro.getNomemae());
            parametros.put("nomePai", membro.getNomepai());
            parametros.put("funcao", membro.getCargo());
            parametros.put("estado", membro.getEstado());
            parametros.put("Batismo", membro.getBatismo());
            parametros.put("matricula", membro.getId());
            parametros.put("naturalidade", membro.getNaturalidade());
            parametros.put("nacionalidade", membro.getNacionalidade());
            parametros.put("congregacao", membro.getIgreja());

            BufferedImage imagemFoto;
            if (membro.getFoto() != null) {
                imagemFoto = ImageIO.read(new ByteArrayInputStream(membro.getFoto()));
            } else {
                InputStream defaultFoto = getClass().getResourceAsStream("/imagens/semFoto.png");
                imagemFoto = ImageIO.read(defaultFoto);
            }
            parametros.put("foto", imagemFoto);

            InputStream imagemFundo = getClass().getResourceAsStream("/relatorios/Slide1.JPG");
            parametros.put("IMAGEM_FUNDO", imagemFundo);

            InputStream relatorioStream = getClass().getResourceAsStream("/relatorios/carteirinhaMambro.jasper");

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(relatorioStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, new JREmptyDataSource());

            HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=carteirinha_" + membro.getId() + ".pdf");

            JasperExportManager.exportReportToPdfStream(jasperPrint, response.getOutputStream());

            facesContext.responseComplete();

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao gerar a carteirinha: " + e.getMessage());
        }
    }

    //metodos para imprimir o comprovante do dizimo.
    public boolean isExibirDialogComprovante() {
        return exibirDialogComprovante;
    }

    public void setExibirDialogComprovante(boolean exibir) {
        this.exibirDialogComprovante = exibir;
    }

    public Dizimo getComprovanteDizimo() {
        return comprovanteDizimo;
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

    public void abrirComprovanteEmNovaAba() {
        FacesContext context = FacesContext.getCurrentInstance();
        HttpSession session = (HttpSession) context.getExternalContext().getSession(true);
        session.setAttribute("comprovanteDizimo", comprovanteDizimo);
    }

    public void excluirMembro(Membro membro) {
        try {
            if (membro == null || membro.getId() == null) {
                Mensagem.msg("Membro inválido.");
                return;
            }

            // 🔎 Recarrega o membro do banco (estado gerenciado)
            Membro membroBanco = salvarmembro.buscarPorId(membro.getId());

            if (membroBanco == null) {
                Mensagem.msg("Membro não encontrado.");
                return;
            }

            // 🔒 Garante que pertence ao cliente logado
            if (membroBanco.getCliente() == null || !membroBanco.getCliente().getId().equals(cliente.getId())) {
                Mensagem.msg("Este membro não pertence à sua igreja.");
                return;
            }

            if (!Boolean.TRUE.equals(membroBanco.getAtivo())) {
                Mensagem.msg("O membro já está inativo.");
                return;
            }

            // 🔥 Marca como inativo (exclusão lógica)
            membroBanco.setAtivo(false);

            // 🔐 Garante tenant
            membroBanco.setTenantId(cliente.getSchemaNome());

            salvarmembro.atualizar(membroBanco);

            // 🔄 Atualiza lista da tela
            membros.removeIf(m -> m.getId().equals(membroBanco.getId()));

            Mensagem.msg("Membro excluído com sucesso.");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao excluir membro.");
        }
    }

    public void pesquisarMembrosInativos() {
        try {
            membros = salvarmembro.buscarMembrosInativosPorCliente(cliente);

            if (membros == null || membros.isEmpty()) {
                Mensagem.msg("Nenhum membro inativo encontrado.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            membros = new ArrayList<>();
            Mensagem.msg("Erro ao buscar membros inativos: " + e.getMessage());
        }
    }

    public void reativarMembro(Membro membro) {
        try {
            if (membro == null || membro.getId() == null) {
                Mensagem.msg("Membro inválido.");
                return;
            }

            // 🔎 Recarrega do banco (entidade gerenciada)
            Membro membroBanco = salvarmembro.buscarPorId(membro.getId());

            if (membroBanco == null) {
                Mensagem.msg("Membro não encontrado.");
                return;
            }

            // 🔒 Garante que pertence ao cliente logado
            if (membroBanco.getCliente() == null
                    || !membroBanco.getCliente().getId().equals(cliente.getId())) {
                Mensagem.msg("Este membro não pertence à sua igreja.");
                return;
            }

            if (Boolean.TRUE.equals(membroBanco.getAtivo())) {
                Mensagem.msg("O membro já está ativo.");
                return;
            }

            // 🔥 Reativa
            membroBanco.setAtivo(true);

            // 🔐 Garante tenant
            membroBanco.setTenantId(cliente.getSchemaNome());

            salvarmembro.atualizar(membroBanco);

            // 🔄 Remove da lista de inativos
            membros.removeIf(m -> m.getId().equals(membroBanco.getId()));

            Mensagem.msg("Membro reativado com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao reativar membro.");
        }
    }

    public void alterarDados() {

        try {
            if (membro == null) {
                Mensagem.msg("Erro: membro não encontrado.");
                return;
            }

            // 🔥 GARANTE TENANT
            membro.setCliente(cliente);

            if (membro.getEndereco() != null) {
                membro.getEndereco().setCliente(cliente);
            }

            salvarFotoNoBanco();

            Mensagem.msg(
                    membro.getFoto() == null
                    ? "ANTES DO MERGE: FOTO NULL"
                    : "ANTES DO MERGE: " + membro.getFoto().length + " bytes"
            );

            salvarmembro.atualizar(membro);

            Mensagem.msg(
                    membro.getFoto() == null
                    ? "DEPOIS DO MERGE: FOTO NULL"
                    : "DEPOIS DO MERGE: " + membro.getFoto().length + " bytes"
            );

            membro = salvarmembro.find(membro.getId());

            Mensagem.msg(
                    membro.getFoto() == null
                    ? "Foto NULL"
                    : "Foto possui " + membro.getFoto().length + " bytes"
            );

            mostrarBotaoSalvar = false;
            Mensagem.msg("Dados alterados com sucesso");
            instanciar();

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao alterar dados: " + e.getMessage());
        }
    }

    public void alterarDadosDizimo() {
        try {
            dizimo.setClienteId(clienteId); // 🔥 GARANTE TENANT
            dizimoservico.atualizar(dizimo);

            Mensagem.msg("Dízimo alterado com sucesso.");
            instanciar();

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao alterar dízimo: " + e.getMessage());
        }
    }

    public String redirecionarParaEdicao(Membro membro) {
        this.membro = membro;
        return "cadastroMembros.xhtml?faces-redirect=true&visualizar=" + membro.getId();
    }

    public String redirecionarDizimoParaEdicao(Dizimo dizimo) {
        this.dizimo = dizimo; // certifique-se de ter o atributo `private Dizimo dizimo;`
        return "cadastroDizimo.xhtml?faces-redirect=true&dizimoId=" + dizimo.getId();
    }

//    public void carregarDados3() {
//        Map<String, String> parametro = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
//        String visualizar = parametro.get("visualizar");
//
//        if (visualizar != null) {
//            mostrarBotaoSalvar = false;
//            mostrarBotaoAlterarStatus = true;
//
//            // Chamada ao método find correto
//            membro = salvarmembro.find(Long.valueOf(visualizar));
//            
//            carregarPreviewDaFotoSalva();
//        }
//    }
    public void carregarDados3() {
        Map<String, String> parametro = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();

        String visualizar = parametro.get("visualizar");

        if (visualizar != null) {
            mostrarBotaoSalvar = false;
            mostrarBotaoAlterarStatus = true;

            membro = salvarmembro.find(Long.valueOf(visualizar));

            if (membro != null && membro.getEndereco() != null) {
                endereco = membro.getEndereco();
            }

            carregarPreviewDaFotoSalva();
        }
    }

    public void carregarDadosDizimos() {
        Map<String, String> parametro = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        String dizimoIdParam = parametro.get("dizimoId");

        if (dizimoIdParam != null) {
            dizimo = dizimoservico.findDizimo(Long.valueOf(dizimoIdParam));

            // Agora seta o membro com base no dízimo
            if (dizimo != null && dizimo.getMembro() != null) {
                this.membro = dizimo.getMembro(); // Aqui o nome já estará preenchido se o membro estiver carregado
            }

            mostrarBotaoSalvar = false;
            mostrarBotaoAlterarStatus = true;
        }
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

    public void abrirCarteirinhaEmNovaAba(Membro membroParam) {
        if (membroParam == null || membroParam.getId() == null) {
            Mensagem.msg("Selecione um membro.");
            return;
        }

        if (cliente == null) {
            Mensagem.msg("Sessão expirada. Faça login novamente.");
            return;
        }

        try {
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSession(true);

            session.setAttribute("tenant", cliente.getSchemaNome());
            session.setAttribute("clienteLogado", cliente);

            System.out.println("=== ABRIR CARTEIRINHA ===");
            System.out.println("session id: " + session.getId());
            System.out.println("tenant salvo: " + session.getAttribute("tenant"));

            String context = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestContextPath();

            String url = context + "/relatorio/carteirinha?id=" + membroParam.getId();

            PrimeFaces.current().executeScript("window.open('" + url + "','_blank')");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.msg("Erro ao abrir carteirinha: " + e.getMessage());
        }
    }

    public MembroServico getGerartabela() {
        return salvarmembro;
    }

    public void setGerartabela(MembroServico salvarmembro) {
        this.salvarmembro = salvarmembro;
    }

    public List<Genero> getGeneros() {
        return generos;
    }

    public void setGeneros(List<Genero> generos) {
        this.generos = generos;
    }

    public List<EstadoCivil> getEstadosCivis() {
        return estadosCivis;
    }

    public void setEstadosCivis(List<EstadoCivil> estadosCivis) {
        this.estadosCivis = estadosCivis;
    }

    public List<Membro> getMembros() {
        return membros;
    }

    public void setMembros(List<Membro> membros) {
        this.membros = membros;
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

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public MembroServico getSalvarmembro() {
        return salvarmembro;
    }

    public void setSalvarmembro(MembroServico salvarmembro) {
        this.salvarmembro = salvarmembro;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public Dizimo getDizimo() {
        return dizimo;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public void setDizimo(Dizimo dizimo) {
        this.dizimo = dizimo;
    }

    public Long getMembroId() {
        return membroId;
    }

    public void setMembroId(Long membroId) {
        this.membroId = membroId;
    }

    public List<Dizimo> getDizimos() {
        return dizimos;
    }

    public void setDizimos(List<Dizimo> dizimos) {
        this.dizimos = dizimos;
    }

    public List<ClassesEbd> getAlunos() {
        return classes;
    }

    public void setAlunos(List<ClassesEbd> alunos) {
        this.classes = alunos;
    }

    public List<ClassesEbd> getClasses() {
        return classes;
    }

    public void setClasses(List<ClassesEbd> classes) {
        this.classes = classes;
    }

    public Professor getProfessor() {
        return professor;
    }

    public void setProfessor(Professor professor) {
        this.professor = professor;
    }

    public List<Professor> getProfessores() {
        return professores;
    }

    public void setProfessores(List<Professor> professores) {
        this.professores = professores;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
    }

    public Part getFoto() {
        return foto;
    }

    public void setFoto(Part foto) {
        this.foto = foto;
    }

    public JasperRelatorio getJasperRelatorio() {
        return jasperRelatorio;
    }

    public void setJasperRelatorio(JasperRelatorio jasperRelatorio) {
        this.jasperRelatorio = jasperRelatorio;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public void setNomeArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public DizimoServico getDizimoservico() {
        return dizimoservico;
    }

    public void setDizimoservico(DizimoServico dizimoservico) {
        this.dizimoservico = dizimoservico;
    }

    public Membro getMembroselecionado() {
        return membroselecionado;
    }

    public void setMembroselecionado(Membro membroselecionado) {
        this.membroselecionado = membroselecionado;
    }

    public String getTermoBusca() {
        return termoBusca;
    }

    public void setTermoBusca(String termoBusca) {
        this.termoBusca = termoBusca;
    }

    public Long getIdSelecionado() {
        return idSelecionado;
    }

    public void setIdSelecionado(Long idSelecionado) {
        this.idSelecionado = idSelecionado;
    }

    public Dizimo getDizimoSelecionado() {
        return dizimoSelecionado;
    }

    public void setDizimoSelecionado(Dizimo dizimoSelecionado) {
        this.dizimoSelecionado = dizimoSelecionado;
    }

    public ClienteIgreja getCliente() {
        return cliente;
    }

    public void setCliente(ClienteIgreja cliente) {
        this.cliente = cliente;
    }

    public List<Congregacao> getCongregacoes() {
        if (congregacoes == null) {
            // Carrega todas as congregações do cliente logado
            congregacoes = congregacaoServico.buscarTodas(); // ou buscarPorCliente(cliente)
        }
        return congregacoes;
    }

    public void setCongregacoes(List<Congregacao> congregacoes) {
        this.congregacoes = congregacoes;
    }

    public CongregacaoServico getCongregacaoServico() {
        return congregacaoServico;
    }

    public void setCongregacaoServico(CongregacaoServico congregacaoServico) {
        this.congregacaoServico = congregacaoServico;
    }

    public Congregacao getCongregacaoSelecionada() {
        return congregacaoSelecionada;
    }

    public void setCongregacaoSelecionada(Congregacao congregacaoSelecionada) {
        this.congregacaoSelecionada = congregacaoSelecionada;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public CepServico getCepServico() {
        return cepServico;
    }

    public void setCepServico(CepServico cepServico) {
        this.cepServico = cepServico;
    }

    public DashBoradManagerCongregacao getDashBoradManagerCongregacao() {
        return dashBoradManagerCongregacao;
    }

    public void setDashBoradManagerCongregacao(DashBoradManagerCongregacao dashBoradManagerCongregacao) {
        this.dashBoradManagerCongregacao = dashBoradManagerCongregacao;
    }

    public StreamedContent getPreviewImagem() {
        return previewImagem;
    }

    public void setPreviewImagem(StreamedContent previewImagem) {
        this.previewImagem = previewImagem;
    }

    public String getPreviewBase64() {
        return previewBase64;
    }

    public void setPreviewBase64(String previewBase64) {
        this.previewBase64 = previewBase64;
    }

    public String getImagemPath() {
        return imagemPath;
    }

    public void setImagemPath(String imagemPath) {
        this.imagemPath = imagemPath;
    }

}
