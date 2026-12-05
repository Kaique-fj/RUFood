package br.ufjf.rufood.persistencia;

import br.ufjf.rufood.exceptions.PersistenciaException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
  {@link BancoDados} 
 */
public final class ArmazenamentoArquivo {
    private ArmazenamentoArquivo() {
    }

    /** Grava o banco fazendo os testes e depois escreve num arquivo temporário e depois o renomeia. */
    public static void salvar(BancoDados banco, Path destino) throws PersistenciaException {
        try {
            Path pasta = destino.toAbsolutePath().getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            Path temporario = destino.resolveSibling(destino.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporario))) {
                out.writeObject(banco);
            }
            Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar os dados em " + destino, e);
        }
    }

     public static BancoDados carregar(Path origem) throws PersistenciaException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(origem))) {
            return (BancoDados) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Não foi possível ler os dados de " + origem, e);
        }
    }

    
    public static void escreverTexto(Path destino, String conteudo) throws PersistenciaException {
        try {
            Files.write(destino, conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar o arquivo " + destino, e);
        }
    }
}
