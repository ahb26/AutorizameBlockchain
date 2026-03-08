require('dotenv').config();
const express = require('express');
const cors = require('cors');
const { PinataSDK } = require('pinata');

const app = express();
app.use(cors());
app.use(express.json());

// Inicialización del SDK v3
const pinata = new PinataSDK({
    pinataJwt: process.env.PINATA_JWT,
    pinataGateway: process.env.PINATA_GATEWAY,
});

// [Rúbrica: POST subirMetada (PedidoJSON)] - 2.5 Puntos
app.post('/subirMetadata', async (req, res) => {
    try {
        const { idPedido, addressCliente, addressAutorizado } = req.body;

        // Validamos datos obligatorios según PDF [cite: 1331, 1332, 1333]
        if (!idPedido || !addressCliente || !addressAutorizado) {
            return res.status(400).json({ error: "Faltan campos obligatorios" });
        }

        const metadataJSON = {
            idPedido: idPedido,
            addressCliente: addressCliente,
            addressAutorizado: addressAutorizado,
            timestamp: new Date().toLocaleString('es-ES'), // [cite: 1334]
            name: `Autorización Pedido #${idPedido}`,
            description: "Metadata generada para el sistema AutoriZame",
            image: "ipfs://bafkreidlpmwutc2gxdfnv7lr75dtp7myrjbjkvinqnwxr4mzh6fzg5ft3y"
        };

        // En pinata@2.x el upload JSON va por red publica/privada
        const upload = await pinata.upload.public.json(metadataJSON);

        console.log("Subida exitosa. CID:", upload.cid);
        res.json({ success: true, cid: upload.cid });

    } catch (error) {
        console.error("Error al subir:", error);
        res.status(500).json({ error: error.message });
    }
});

// [Rúbrica: GET recuperarMetadata(cid)] - 2.5 Puntos
app.get('/recuperarMetadata/:cid', async (req, res) => {
    try {
        const { cid } = req.params;

        // En pinata@2.x hay que usar gateways.public/private
        const response = await pinata.gateways.public.get(cid);

        res.json({
            success: true,
            metadata: response.data
        });

    } catch (error) {
        console.error("Error al recuperar:", error);
        res.status(500).json({ error: "No se pudo recuperar la metadata" });
    }
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => console.log(`Servidor en puerto ${PORT}`));
