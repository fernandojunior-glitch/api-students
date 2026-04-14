package br.edu.imepac.api_student.controllers;

import br.edu.imepac.api_student.entities.Student;
import br.edu.imepac.api_student.services.StudentService;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;

// StudentController — api_student_LucasL
//
// Esse cara e o ponto de entrada da API. Toda requisicao HTTP que
// bater em /students vai cair aqui primeiro. Ele nao faz logica
// de negocio nenhuma — so repassa pro service e formata a resposta.
// Se voce ta procurando onde as regras de verdade acontecem, vai
// no StudentService. Aqui e so a porta de entrada.

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    // Injecao via construtor. O Spring ja resolve sozinho.
    // Poderia usar @Autowired no campo? Poderia. Mas ai voce nao
    // consegue testar essa classe passando um mock no construtor,
    // e fica aquela dependencia escondida. Com construtor, ta na cara
    // o que a classe precisa pra funcionar. Time nenhum em empresa
    // seria vai reclamar de voce fazer assim.
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // POST /students
    //
    // Cria um aluno novo. O cliente manda o JSON no body, a gente
    // salva no banco e devolve 201.
    //
    // Um detalhe que muita gente ignora: 201 nao e so um numero bonito.
    // Ele tem um significado especifico no HTTP — "recurso criado com
    // sucesso". E o header Location que a gente manda junto diz onde
    // esse recurso mora agora. Tipo quando voce faz um pedido online
    // e recebe "pedido criado, acompanhe em tal link". Mesma ideia.
    // Se voce devolver 200 num POST de criacao, funciona? Funciona.
    // Mas qualquer dev que consumir sua API vai estranhar.
    @PostMapping
    public ResponseEntity<Student> cadastrar(@RequestBody Student student) {
        Student salvo = studentService.create(student);

        // Monta a URL /students/{id} do aluno recem-criado.
        // O ServletUriComponentsBuilder pega o endereco da requisicao
        // atual e gruda o id no final. Nao precisa concatenar string
        // na mao — isso aqui ja faz o trabalho sujo.
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();

        return ResponseEntity.created(location).body(salvo);
    }

    // GET /students
    //
    // Lista todo mundo. Sem filtro, sem paginacao, sem frescura.
    // Num projeto real voce ia querer paginacao aqui (imagina retornar
    // 50 mil registros de uma vez), mas pro nosso caso ta ok assim.
    @GetMapping
    public ResponseEntity<List<Student>> listar() {
        List<Student> todos = studentService.listarTodos();
        return ResponseEntity.ok(todos);
    }

    // GET /students/{id}
    //
    // Busca um aluno especifico. Se achar, 200. Se nao, 404.
    // Parece obvio, ne? Mas o controller original deixava o
    // NoSuchElementException estourar sem tratamento, e o cliente
    // recebia um 500 com stack trace. Ninguem merece debugar isso
    // do lado do frontend.
    @GetMapping("/{id}")
    public ResponseEntity<Student> buscarPorId(@PathVariable Long id) {
        try {
            Student encontrado = studentService.buscarPorId(id);
            return ResponseEntity.ok(encontrado);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // PUT /students/{id}
    //
    // Atualiza o aluno inteiro. INTEIRO. Se o cliente mandar so o
    // nome e esquecer do email, o email vai virar null. Esse e o
    // trato do PUT: voce ta dizendo "esse e o objeto completo agora,
    // joga fora o que tinha antes".
    //
    // Ja vi gente usando PUT achando que era igual PATCH e depois
    // quebrando a cabeca pra entender por que os campos sumiam.
    // A diferenca importa.
    @PutMapping("/{id}")
    public ResponseEntity<Student> atualizar(@PathVariable Long id, @RequestBody Student student) {
        try {
            Student atualizado = studentService.atualizarStudent(id, student);
            return ResponseEntity.ok(atualizado);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // PATCH /students/{id}
    //
    // Atualiza so o que foi mandado. O resto fica como esta.
    // Tipo: o aluno trocou de email mas o nome continua o mesmo.
    // Voce manda { "email": "novo@mail.com" } e pronto, so o
    // email muda.
    //
    // No dia a dia, PATCH aparece bastante em telas de edicao
    // onde o usuario mexe num campo de cada vez. Nao faz sentido
    // mandar o objeto inteiro so porque o cara mudou o telefone.
    @PatchMapping("/{id}")
    public ResponseEntity<Student> atualizarParcial(@PathVariable Long id, @RequestBody Student student) {
        try {
            Student atualizado = studentService.atualizarParcial(id, student);
            return ResponseEntity.ok(atualizado);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /students/{id}
    //
    // Apaga o aluno e devolve 204 (No Content). 204 porque depois
    // de apagar nao tem nada pra devolver no corpo — o aluno nao
    // existe mais, que objeto voce ia mandar de volta?
    // Se o id nao existir, 404.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            studentService.deletar(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // HEAD /students/{id}
    //
    // Mesma coisa que o GET, so que sem corpo na resposta.
    // O servidor responde "200, ta aqui" ou "404, nao achei",
    // mas nao manda dado nenhum. Voce so queria saber se o
    // aluno existe, nao precisava dos dados dele.
    //
    // Quando isso e util? Quando alguma integracao quer checar
    // se o recurso ta la antes de fazer uma chamada mais pesada.
    // Economiza banda e tempo.
    @RequestMapping(value = "/{id}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> verificarExistencia(@PathVariable Long id) {
        try {
            studentService.buscarPorId(id);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // OPTIONS /students
    //
    // Responde "o que da pra fazer aqui?". O header Allow volta
    // com a lista de metodos aceitos nessa rota.
    //
    // Se voce ja abriu o DevTools do navegador e viu uma requisicao
    // OPTIONS aparecendo do nada antes do seu POST, e o CORS fazendo
    // o chamado "preflight". O navegador ta perguntando pro servidor
    // se aquela operacao e permitida antes de executar de verdade.
    // Entao sim, esse endpoint nao e enfeite.
    @RequestMapping(value = "", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> opcoesColecao() {
        return ResponseEntity.ok()
                .allow(
                        HttpMethod.GET,
                        HttpMethod.POST,
                        HttpMethod.OPTIONS
                )
                .build();
    }

    // OPTIONS /students/{id}
    //
    // Mesma ideia, so que pro recurso individual. Aqui os metodos
    // permitidos sao mais porque voce pode fazer mais coisas com
    // um aluno especifico do que com a colecao toda.
    @RequestMapping(value = "/{id}", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> opcoesRecurso() {
        return ResponseEntity.ok()
                .allow(
                        HttpMethod.GET,
                        HttpMethod.PUT,
                        HttpMethod.PATCH,
                        HttpMethod.DELETE,
                        HttpMethod.HEAD,
                        HttpMethod.OPTIONS
                )
                .build();
    }
}
