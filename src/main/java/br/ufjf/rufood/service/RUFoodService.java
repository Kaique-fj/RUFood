/*
 * RUFood - Trabalho Prático de Orientação a Objetos (DCC/UFJF)
 *
 * Autores (nome - matrícula):
 *   Arthur Von-Held - 202565006AB
 *   Gabriel Paixão Troccoli - 202565143AB
 *   Guilherme Chicarelli Rodrigues - 202565037AB
 *   Ian Dolabela Mendonça - 202665237A
 *   Kaique Silveira da Silva - 202665043A
 *   Rodrigo Mendonça Rizzo - 202665078A
 */
<<<<<<< HEAD
=======

>>>>>>> b352b8162c64ef56a76d7a27ffabdbfefbcdb209
package br.ufjf.rufood.service;

import br.ufjf.rufood.interfaces.CalculadoraFrete;
import br.ufjf.rufood.exceptions.AutenticacaoException;
import br.ufjf.rufood.exceptions.CodigoEntregaInvalidoException;
import br.ufjf.rufood.exceptions.PersistenciaException;
import br.ufjf.rufood.exceptions.RegraNegocioException;
import br.ufjf.rufood.exceptions.SaldoInsuficienteException;
import br.ufjf.rufood.exceptions.TransicaoInvalidaException;
import br.ufjf.rufood.exceptions.ValidacaoException;
import br.ufjf.rufood.model.Avaliacao;
import br.ufjf.rufood.model.Cliente;
import br.ufjf.rufood.model.Cupom;
import br.ufjf.rufood.model.FreteSimples;
import br.ufjf.rufood.model.ItemCardapio;
import br.ufjf.rufood.model.ItemPedido;
import br.ufjf.rufood.model.Motoboy;
import br.ufjf.rufood.model.Orcamento;
import br.ufjf.rufood.model.Pedido;
import br.ufjf.rufood.model.Restaurante;
import br.ufjf.rufood.model.SituacaoPedido;
import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.persistence.ArmazenamentoArquivo;
import br.ufjf.rufood.persistence.BancoDados;
import br.ufjf.rufood.util.Texto;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Fachada com todas as regras de negócio que envolvem mais de uma entidade
 * (autenticação, pedidos, pagamento, entregas, extrato). A interface gráfica só
 * conversa com esta classe; ela aplica as regras e persiste os dados em arquivo
 * após cada operação que altera o estado.
 */
public class RUFoodService {
    private final Path arquivo;
    private final BancoDados banco;
    private final CalculadoraFrete calculadoraFrete = new FreteSimples();
    private final SecureRandom aleatorio = new SecureRandom();

    /** Carrega os dados do arquivo, se existir; senão começa com uma base vazia. */
    public RUFoodService(Path arquivo) throws PersistenciaException {
        this.arquivo = arquivo;
        this.banco = Files.exists(arquivo) ? ArmazenamentoArquivo.carregar(arquivo) : new BancoDados();
    }

    public boolean isBaseVazia() {
        return banco.getUsuarios().listar().isEmpty();
    }

    public void persistir() throws PersistenciaException {
        ArmazenamentoArquivo.salvar(banco, arquivo);
    }

    // ================= usuários =================

    public Usuario autenticar(String email, String senha) throws AutenticacaoException {
        for (Usuario u : banco.getUsuarios().listar()) {
            if (u.autentica(email, senha)) {
                return u;
            }
        }
        throw new AutenticacaoException("E-mail ou senha inválidos.");
    }

    public <T extends Usuario> Optional<T> buscarUsuario(int id, Class<T> tipo) {
        return banco.getUsuarios().buscar(id).filter(tipo::isInstance).map(tipo::cast);
    }

    public Usuario cadastrar(Usuario novo) throws RegraNegocioException, PersistenciaException {
        verificarUnicidade(novo.getClass(), novo.getEmail(), novo.getDocumento(), null);
        banco.getUsuarios().salvar(novo);
        persistir();
        return novo;
    }

    /**
     * Edita os dados de uma conta mantendo e-mail e documento únicos. A unicidade é
     * verificada antes de alterar o objeto, então um erro não deixa a conta pela metade.
     */
    public void editarConta(Usuario usuario, String nome, String email, String senha, String documento,
                            br.ufjf.rufood.model.Endereco endereco)
            throws ValidacaoException, RegraNegocioException, PersistenciaException {
        verificarUnicidade(usuario.getClass(), Validador.email(email),
                Validador.obrigatorio(usuario.getRotuloDocumento(), documento).replaceAll("\\D", ""), usuario);
        usuario.editar(nome, email, senha, documento, endereco);
        persistir();
    }

    private void verificarUnicidade(Class<? extends Usuario> tipo, String email, String documento, Usuario ignorar)
            throws RegraNegocioException {
        for (Usuario u : banco.getUsuarios().listar()) {
            if (u == ignorar) {
                continue;
            }
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new RegraNegocioException("Já existe uma conta com este e-mail.");
            }
            if (u.getClass() == tipo && u.getDocumento().equals(documento)) {
                throw new RegraNegocioException("Já existe uma conta com este " + u.getRotuloDocumento() + ".");
            }
        }
    }

    /** Remove a conta, desde que não haja pedidos em andamento envolvendo o usuário. */
    public void removerConta(Usuario usuario) throws RegraNegocioException, PersistenciaException {
        for (Pedido p : banco.getPedidos().listar()) {
            if (usuario.participaDe(p) && p.getSituacao().isEmAndamento()) {
                throw new RegraNegocioException("Não é possível remover a conta: há pedidos em andamento (#"
                        + p.getId() + "). Aguarde a conclusão.");
            }
        }
        banco.getUsuarios().remover(usuario.getId());
        persistir();
    }

    // ================= pedidos (comum) =================

    /** Pedidos do usuário: os que aguardam ação dele primeiro, depois os mais recentes. */
    public List<Pedido> listarPedidos(Usuario usuario) {
        List<Pedido> lista = banco.getPedidos().filtrar(usuario::participaDe);
        lista.sort(Comparator.comparing((Pedido p) -> !usuario.aguardaAcao(p)).thenComparing(Pedido::getId,
                Comparator.reverseOrder()));
        return lista;
    }

    public int contarAguardandoAcao(Usuario usuario) {
        return (int) listarPedidos(usuario).stream().filter(usuario::aguardaAcao).count();
    }

    // ================= cliente =================

    public List<Restaurante> buscarRestaurantes(String termo) {
        String t = Texto.normalizar(termo);
        List<Restaurante> resultado = new ArrayList<>();
        for (Usuario u : banco.getUsuarios().listar()) {
            if (u instanceof Restaurante) {
                Restaurante r = (Restaurante) u;
                if (t.isEmpty() || Texto.normalizar(r.getNome()).contains(t)
                        || Texto.normalizar(r.getTipoComida()).contains(t)) {
                    resultado.add(r);
                }
            }
        }
        return resultado;
    }

    public int contarEmAndamento(Restaurante r) {
        return banco.getPedidos().filtrar(p -> p.getRestauranteId() == r.getId()
                && p.getSituacao().isEmAndamento()).size();
    }

    public boolean aceitaPedidos(Restaurante r) {
        return r.isAberto() && contarEmAndamento(r) < r.getLimitePedidos();
    }

    /** Situação operacional mostrada ao Cliente: Aberto, Fechado ou Limite de pedidos atingido. */
    public String situacaoOperacional(Restaurante r) {
        if (!r.isAberto()) {
            return "Fechado";
        }
        return contarEmAndamento(r) >= r.getLimitePedidos() ? "Limite de pedidos atingido" : "Aberto";
    }

    public void adicionarCredito(Cliente cliente, BigDecimal valor) throws ValidacaoException, PersistenciaException {
        cliente.creditar(valor);
        persistir();
    }

    /**
     * Monta o orçamento (itens, desconto, frete e total) validando todas as regras:
     * restaurante aberto e abaixo do limite, itens disponíveis, quantidades positivas
     * e cupom do próprio restaurante e dentro da validade.
     */
    public Orcamento orcar(Cliente cliente, Restaurante restaurante, Map<ItemCardapio, Integer> quantidades,
                           String codigoCupom) throws RegraNegocioException, ValidacaoException {
        if (!restaurante.isAberto()) {
            throw new RegraNegocioException("O restaurante está fechado e não recebe pedidos.");
        }
        if (!aceitaPedidos(restaurante)) {
            throw new RegraNegocioException("O restaurante atingiu o limite de pedidos em andamento.");
        }
        if (quantidades == null || quantidades.isEmpty()) {
            throw new ValidacaoException("Adicione ao menos um item ao pedido.");
        }
        List<ItemPedido> itens = new ArrayList<>();
        for (Map.Entry<ItemCardapio, Integer> e : quantidades.entrySet()) {
            ItemCardapio item = e.getKey();
            Validador.inteiroPositivo("Quantidade de " + item.getNome(), e.getValue());
            if (!item.isDisponivel()) {
                throw new RegraNegocioException("O item \"" + item.getNome() + "\" não está disponível.");
            }
            itens.add(new ItemPedido(item.getNome(), item.getPreco(), e.getValue()));
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemPedido i : itens) {
            subtotal = subtotal.add(i.getSubtotal());
        }
        BigDecimal desconto = BigDecimal.ZERO.setScale(2);
        String codigo = null;
        if (codigoCupom != null && !codigoCupom.trim().isEmpty()) {
            Cupom cupom = restaurante.buscarCupom(codigoCupom);
            if (cupom == null) {
                throw new RegraNegocioException("Cupom inválido para este restaurante.");
            }
            if (!cupom.estaValido(LocalDate.now())) {
                throw new RegraNegocioException("O cupom " + cupom.getCodigo() + " está vencido.");
            }
            desconto = cupom.calcularDesconto(subtotal);
            codigo = cupom.getCodigo();
        }
        int distancia = restaurante.getEndereco().distanciaPara(cliente.getEndereco());
        BigDecimal frete = calculadoraFrete.calcular(distancia).setScale(2);
        return new Orcamento(itens, desconto, frete, distancia, codigo);
    }

    /** Confirma o pedido: debita o total do saldo (se insuficiente, o pedido não é realizado). */
    public Pedido realizarPedido(Cliente cliente, Restaurante restaurante, Map<ItemCardapio, Integer> quantidades,
                                 String codigoCupom)
            throws RegraNegocioException, ValidacaoException, SaldoInsuficienteException, PersistenciaException {
        Orcamento orcamento = orcar(cliente, restaurante, quantidades, codigoCupom);
        cliente.debitar(orcamento.getTotal());
        String codigoEntrega = String.format("%04d", aleatorio.nextInt(10000));
        Pedido pedido = new Pedido(cliente, restaurante, orcamento, codigoEntrega);
        banco.getPedidos().salvar(pedido);
        persistir();
        return pedido;
    }

    /** Avalia restaurante e motoboy (1 a 5) e, opcionalmente, dá gorjeta debitada do saldo. */
    public void avaliarPedido(Cliente cliente, Pedido pedido, int notaRestaurante, int notaMotoboy, BigDecimal gorjeta)
            throws RegraNegocioException, ValidacaoException, SaldoInsuficienteException, PersistenciaException {
        if (!cliente.participaDe(pedido)) {
            throw new RegraNegocioException("Este pedido não é seu.");
        }
        if (pedido.getSituacao() != SituacaoPedido.ENTREGUE) {
            throw new RegraNegocioException("Só é possível avaliar pedidos já entregues.");
        }
        if (pedido.isAvaliado()) {
            throw new RegraNegocioException("Este pedido já foi avaliado.");
        }
        Validador.nota(notaRestaurante);
        Validador.nota(notaMotoboy);
        BigDecimal g = gorjeta == null ? BigDecimal.ZERO.setScale(2) : Validador.naoNegativo("Gorjeta", gorjeta);
        cliente.debitar(g);
        buscarUsuario(pedido.getRestauranteId(), Restaurante.class)
                .ifPresent(r -> adicionar(r, pedido, notaRestaurante));
        if (pedido.getMotoboyId() != null) {
            buscarUsuario(pedido.getMotoboyId(), Motoboy.class).ifPresent(m -> adicionar(m, pedido, notaMotoboy));
        }
        pedido.registrarAvaliacao(notaRestaurante, notaMotoboy, g);
        persistir();
    }

    private void adicionar(br.ufjf.rufood.interfaces.Avaliavel alvo, Pedido pedido, int nota) {
        try {
            alvo.adicionarAvaliacao(new Avaliacao(pedido.getId(), nota));
        } catch (ValidacaoException e) {
            throw new IllegalStateException(e); // nota já foi validada acima
        }
    }

    // ================= restaurante =================

    public void aceitarPedido(Restaurante restaurante, Pedido pedido)
            throws RegraNegocioException, TransicaoInvalidaException, PersistenciaException {
        verificarDoRestaurante(restaurante, pedido);
        pedido.aceitar();
        persistir();
    }

    /** Recusa o pedido e devolve o valor total ao saldo do Cliente. */
    public void recusarPedido(Restaurante restaurante, Pedido pedido)
            throws RegraNegocioException, TransicaoInvalidaException, PersistenciaException {
        verificarDoRestaurante(restaurante, pedido);
        pedido.recusar();
        buscarUsuario(pedido.getClienteId(), Cliente.class).ifPresent(c -> c.estornar(pedido.getTotal()));
        persistir();
    }

    private void verificarDoRestaurante(Restaurante restaurante, Pedido pedido) throws RegraNegocioException {
        if (!restaurante.participaDe(pedido)) {
            throw new RegraNegocioException("Este pedido não pertence ao seu restaurante.");
        }
    }

    // ================= motoboy =================

    /** Pedidos aceitos pelo restaurante, sem entregador e compatíveis com as preferências do motoboy. */
    public List<Pedido> pedidosDisponiveis(Motoboy motoboy) {
        return banco.getPedidos().filtrar(p -> p.getSituacao() == SituacaoPedido.EM_PREPARO
                && p.getMotoboyId() == null && motoboy.aceita(p));
    }

    public void assumirPedido(Motoboy motoboy, Pedido pedido) throws RegraNegocioException, PersistenciaException {
        if (!pedidosDisponiveis(motoboy).contains(pedido)) {
            throw new RegraNegocioException("Este pedido não está mais disponível para você.");
        }
        pedido.atribuirMotoboy(motoboy);
        persistir();
    }

    /** O Motoboy retira o pedido no restaurante: Em preparo → Em entrega. */
    public void confirmarRetirada(Motoboy motoboy, Pedido pedido)
            throws RegraNegocioException, TransicaoInvalidaException, PersistenciaException {
        verificarDoMotoboy(motoboy, pedido);
        pedido.iniciarEntrega();
        persistir();
    }

    /** Encerra a entrega apenas se o código informado for o do pedido. */
    public void encerrarEntrega(Motoboy motoboy, Pedido pedido, String codigo)
            throws RegraNegocioException, TransicaoInvalidaException, CodigoEntregaInvalidoException,
            PersistenciaException {
        verificarDoMotoboy(motoboy, pedido);
        pedido.concluir(codigo);
        persistir();
    }

    private void verificarDoMotoboy(Motoboy motoboy, Pedido pedido) throws RegraNegocioException {
        if (!motoboy.participaDe(pedido)) {
            throw new RegraNegocioException("Este pedido não foi assumido por você.");
        }
    }

    /** Entregas concluídas do motoboy, da mais antiga para a mais recente. */
    public List<Pedido> extrato(Motoboy motoboy) {
        List<Pedido> lista = banco.getPedidos().filtrar(
                p -> motoboy.participaDe(p) && p.getSituacao() == SituacaoPedido.ENTREGUE);
        lista.sort(Comparator.comparing(Pedido::getEntregueEm));
        return lista;
    }

    /** Ganho (frete + gorjeta) somado por dia. */
    public Map<LocalDate, BigDecimal> ganhoPorDia(Motoboy motoboy) {
        Map<LocalDate, BigDecimal> mapa = new TreeMap<>();
        for (Pedido p : extrato(motoboy)) {
            mapa.merge(p.getEntregueEm().toLocalDate(), p.getFrete().add(p.getGorjeta()), BigDecimal::add);
        }
        return mapa;
    }

    /** Extrato em texto (também usado na exportação para arquivo). */
    public String extratoTexto(Motoboy motoboy) {
        StringBuilder sb = new StringBuilder("EXTRATO DE ENTREGAS — " + motoboy.getNome() + "\n\n");
        for (Pedido p : extrato(motoboy)) {
            sb.append(String.format("Pedido #%d | %s | frete %s | gorjeta %s%n", p.getId(),
                    p.getEntregueEm().format(Texto.DATA_HORA), Texto.moeda(p.getFrete()),
                    Texto.moeda(p.getGorjeta())));
        }
        sb.append("\nGANHO POR DIA\n");
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<LocalDate, BigDecimal> e : ganhoPorDia(motoboy).entrySet()) {
            sb.append(e.getKey().format(Texto.DATA)).append(": ").append(Texto.moeda(e.getValue())).append('\n');
            total = total.add(e.getValue());
        }
        sb.append("TOTAL: ").append(Texto.moeda(total)).append('\n');
        return sb.toString();
    }

    public void exportarExtrato(Motoboy motoboy, Path destino) throws PersistenciaException {
        ArmazenamentoArquivo.escreverTexto(destino, extratoTexto(motoboy));
    }
}
