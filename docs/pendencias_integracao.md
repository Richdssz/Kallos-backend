# Pendências de Integração — Backend

Lista de pontos de integração entre os módulos do time (atualizada após merge do PR #2 do Ruan e migração N:N do Supabase).

---

## Módulo: Pacientes (`Richard Silva`)

- [x] **Autenticação JWT — `psicologoId` dinâmico** (`UsuarioAutenticadoProvider` lendo `SecurityContextHolder` + `UsuarioRepository`).
- [x] **Vínculo N:N em `psicologo_pacientes`** (`@ManyToMany` + `@JoinTable` em `Paciente`, gravado automaticamente no `cadastrar` e verificado em `PacienteRepository`).
- [x] **Preencher `ultimaSessao` nos DTOs de paciente** (`PacienteResponseDTO` e `PacienteResumoDTO` consultando `SessaoRepository`).
- [x] **Criação automática de `Prontuario` (`1:1`) no cadastro** (`Micael Barros` — `RF-B15`, `RF-B43`): implementado em `PacienteServiceImpl.criarProntuarioEVinculoInicial(Paciente)` chamando `ProntuarioService.criarProntuarioInicial(Long)` e mapeado `@OneToOne` em `Prontuario`.

---

## Módulo: Sessões (`Richard Silva`)

- [x] **Validar vínculo do paciente no N:N (`psicologo_pacientes`) ao agendar sessão** (`ValidadorVinculoPaciente` — `RF-B31`).
- [x] **Expor `GET /api/pacientes/{id}/sessoes`** (`PacienteController` — `RF-B32`).
- [ ] **Buscar `valor_padrao_sessao` em `Consultorio` quando o valor for omitido** (`Matheus Alves` — `RF-B23`): substituir `VALOR_PADRAO_CONSULTORIO` em `SessaoServiceImpl.resolverValorPadrao(...)` assim que `Consultorio` for criado.

---

## Outros módulos (pós-migração N:N)

- [ ] **Mapear `@ManyToMany` + `@JoinTable(name = "consultorio_psicologos")` em `Psicologo`** assim que `Consultorio.java` (`Matheus Alves`) for criado.

---

## Módulo: Evoluções (`Matheus Alves`)

- [x] **Conferir a migração V2**: `novobanco.md` usa `psicologo_pacientes` e não apresenta tabela `abordagem` nem coluna `ativo` no vínculo. O serviço verifica a associação existente via `PacienteRepository.findByIdAcessivelPorPsicologo(...)`.
- [ ] **Confirmar a regra de desvinculação e as funções RLS no banco**: o resumo da migração lista `private.pode_registrar_evolucao(...)` e `private.pode_ver_evolucao(...)`, mas não mostra suas definições. É necessário confirmar se remover o par em `psicologo_pacientes` representa a desativação do vínculo e se as regras Java e RLS ficam alinhadas.
