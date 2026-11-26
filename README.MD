## Decisões de escopo e funcionalidades removidas

Para reduzir a complexidade e garantir a conclusão do projeto
dentro do prazo, algumas funcionalidades da proposta inicial
foram removidas ou simplificadas.

| Funcionalidade original | Decisão | Justificativa |
|---|---|---|
| Excluir eventos | Removida | O cancelamento será feito pela alteração de status |
| Listar todas as inscrições | Removida | Consultas serão direcionadas por evento ou participante |
| Consultar inscrição por ID | Removida | Não é essencial ao fluxo principal |
| Consultar avaliação por ID | Removida | Consulta será realizada por evento |
| Atualizar avaliação | Removida | Avaliações não poderão ser editadas nesta versão |
| Excluir avaliação | Removida | Não é essencial ao fluxo principal |
| Categorias de eventos | Removidas | Funcionalidade opcional |
| Autenticação JWT | Não implementada | Não é requisito obrigatório |
| Métricas avançadas | Não implementadas | Fora do escopo mínimo |
| Tolerância avançada a falhas | Não implementada | Fora do escopo mínimo |

### Funcionalidades preservadas

- Três microsserviços independentes.
- Persistência com Hibernate ORM.
- Bancos de dados separados logicamente.
- Comunicação REST entre microsserviços.
- Validação de dados.
- Tratamento básico de erros.
- Documentação OpenAPI.
- Testes automatizados.
- Verificação de saúde dos serviços.
