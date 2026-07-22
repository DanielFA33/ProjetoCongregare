let podeFecharLoading = false;

function iniciarLoadingComDelay() {
    PF('statusDialog').show();
    podeFecharLoading = false;
    setTimeout(function() {
        podeFecharLoading = true;
    }, 5000); // Tempo mínimo antes de permitir fechar o loading
}

function fecharLoadingQuandoPossivel() {
    if (podeFecharLoading) {
        PF('statusDialog').hide();
    } else {
        setTimeout(fecharLoadingQuandoPossivel, 500); // Tenta de novo
    }
}


function gerarComLoading() {
    PF('dlgCarregando').show();

    PrimeFaces.ajax.Request.handle({
        source: 'formRelatorio:btnRelatorio',
        process: 'formRelatorio',
        update: '@none',
        onstart: function () {
            return true;
        },
        onsuccess: function () {
            PF('dlgCarregando').hide();
        },
        params: [
            { name: 'gerarRelatorio', value: true }
        ]
    });
}
