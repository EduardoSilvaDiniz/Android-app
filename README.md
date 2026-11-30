# Automação local

## Conectar ao n8n

Na primeira abertura, informe o endereço base do n8n, sem acrescentar `/webhook-test/app`.
Por exemplo: `http://192.168.1.20:5678`. O celular precisa alcançar esse endereço pela
rede local; para acesso fora dela, use HTTPS e uma URL protegida. A tela de conexão verifica
`/healthz/readiness`.

O leitor envia o conteúdo decodificado do QR Code em uma chamada `POST` para
`/webhook-test/app`, com este JSON:

```json
{
  "url": "https://site-da-nota/consulta",
  "wait_indefinitely": false
}
```

No n8n, crie um Webhook `POST` com o caminho `app`, processe `{{$json.body.url}}` e termine
com um node **Respond to Webhook**. A resposta desse node aparece no aplicativo. O modo normal
aguarda até 30 segundos; o modo de testes remove o limite de espera do aplicativo, mas um
timeout configurado no n8n, proxy ou servidor ainda pode encerrar a conexão.

## Formato das respostas das notas no app

O app consulta `GET /webhook/nfce_receipts` para montar a lista. A resposta precisa ser um array
ou um objeto com a propriedade `receipts`/`data`. Cada nota deve ter um `access_key` de 44
dígitos: essa é a chave que o app usa para abrir os detalhes. Também são aceitos `chave_acesso`
e `accessKey` como nomes alternativos para esse campo.

```json
{
  "success": true,
  "receipts": [
  {
    "id": 15,
    "access_key": "chave-de-acesso",
    "issuer_name": "Mercado Exemplo",
    "issuer_cnpj": "00000000000000",
    "issuer_address": "Rua Exemplo",
    "invoice_number": "123",
    "series": "1",
    "issued_at": "2026-11-30T10:00:00",
    "total_items": 2,
    "totals": { "invoice_total": "25.90" }
  }
  ]
}
```

Ao tocar numa nota, o app chama `GET /webhook/nfce_items?access_key=<chave>`. Responda com
`receipt` e `items`, mantendo a chave de acesso na nota:

```json
{
  "receipt": {
    "id": 15,
    "access_key": "chave-de-acesso",
    "issuer_name": "Mercado Exemplo",
    "issuer_cnpj": "00000000000000",
    "issuer_address": "Rua Exemplo",
    "invoice_number": "123",
    "series": "1",
    "issued_at": "2026-11-30T10:00:00",
    "total_items": 2,
    "totals": { "invoice_total": "25.90" }
  },
  "items": [
    {
      "id": 31,
      "nfce_receipt_id": 15,
      "name": "Produto",
      "product_code": "ABC",
      "quantity": "2.0000",
      "unit": "UN",
      "unit_price": "12.95",
      "line_total": "25.90"
    }
  ]
}
```

No n8n, use `{{$json.query.access_key}}` como parâmetro para buscar a nota pela coluna
`nfce_receipts.access_key` e os itens relacionados por
`nfce_items.nfce_receipt_id = nfce_receipts.id`. Retorne somente os campos necessários.