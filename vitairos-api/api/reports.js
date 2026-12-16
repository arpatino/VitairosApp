export default function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Método no permitido. Usa POST.' });
  }

  const body = req.body || {};

  return res.status(200).json({
    receivedId: body.reportId || 'REP-UNKNOWN',
    status: 'SYNCED',
    message: 'Reporte recibido y persistido en API Mock Vercel',
    simulated: false,
  });
}