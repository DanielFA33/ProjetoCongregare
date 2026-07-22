function formatarCpfOpcional(input) {
    const valorOriginal = input.value;

    // Remove pontuações temporariamente
    const valorSemFormatacao = valorOriginal.replace(/\D/g, '');

    // Se for só números, até 11, aplica a máscara
    if (/^\d+$/.test(valorOriginal.replace(/[.\-]/g, ''))) {
        let valorLimitado = valorSemFormatacao.slice(0, 11); // Corta nos 11 primeiros dígitos

        if (valorLimitado.length > 0) {
            valorLimitado = valorLimitado.replace(/(\d{3})(\d)/, '$1.$2');
            valorLimitado = valorLimitado.replace(/(\d{3})(\d)/, '$1.$2');
            valorLimitado = valorLimitado.replace(/(\d{3})(\d{1,2})$/, '$1-$2');
        }

        input.value = valorLimitado;
    } else {
        // Caso tenha letras (nome, misto), não formatar nem remover
        input.value = valorOriginal;
    }
}
