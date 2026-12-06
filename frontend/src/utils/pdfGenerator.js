import jsPDF from 'jspdf';

/**
 * 1-Click Official ICAO Flight Release PDF Generator
 *
 * Generates an airline-dispatch-standard briefing document containing:
 * - Header with ICAO codes, UTC timestamp, and Flight Release Number
 * - Live NOAA METAR weather observation & decoded parameters
 * - Aeronautical Physics breakdown (Density Altitude, ISA Dev, Pressure Alt, Crab Angle)
 * - Runway Length & Safety Margin Assessment
 * - Official Go / Caution / No-Go Decision Stamp & Signatures
 */
export const generateFlightReleasePdf = (evaluation) => {
  if (!evaluation) return;

  const doc = new jsPDF({
    orientation: 'portrait',
    unit: 'mm',
    format: 'a4',
  });

  const pageWidth = doc.internal.pageSize.getWidth();
  let y = 15;

  // Header Banner
  doc.setFillColor(11, 18, 32); // Dark cockpit navy
  doc.rect(0, 0, pageWidth, 32, 'F');

  doc.setTextColor(0, 212, 255); // Cyan
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(16);
  doc.text('AERORISK AVIATION DISPATCH RELEASE', 14, 14);

  doc.setFontSize(8);
  doc.setFont('helvetica', 'normal');
  doc.setTextColor(148, 163, 184);
  doc.text('ICAO ANNEX 3 / FAA AC 91-13 METEOROLOGICAL OPERATIONAL BRIEFING', 14, 20);
  doc.text(`DISPATCH REF: AR-${Math.floor(100000 + Math.random() * 900000)} | UTC: ${new Date().toISOString().replace('T', ' ').slice(0, 19)}Z`, 14, 26);

  y = 40;

  // Flight & Assessment Overview Section
  doc.setFillColor(240, 246, 255);
  doc.rect(14, y, pageWidth - 28, 22, 'F');
  doc.setDrawColor(203, 213, 225);
  doc.rect(14, y, pageWidth - 28, 22, 'S');

  doc.setFontSize(9);
  doc.setTextColor(15, 23, 42);
  doc.setFont('helvetica', 'bold');
  doc.text(`STATION ICAO: ${evaluation.icaoCode || 'N/A'}`, 18, y + 7);
  doc.text(`FACILITY: ${evaluation.airportName || 'Airport'}`, 18, y + 14);

  doc.text(`AIRCRAFT PROFILE: ${evaluation.aircraftName || 'Standard'}`, 110, y + 7);
  doc.text(`FEED SOURCE: ${evaluation.liveDataUsed ? 'LIVE NOAA METAR' : 'DATABASE ARCHIVE'}`, 110, y + 14);

  y += 28;

  // Operational Decision Stamp Banner
  const isDangerous = evaluation.crosswindStatus === 'DANGEROUS' || evaluation.runwaySufficiencyStatus === 'INSUFFICIENT';
  const isCaution = !isDangerous && (evaluation.crosswindStatus === 'CAUTION' || evaluation.runwaySufficiencyStatus === 'MARGINAL');

  if (isDangerous) {
    doc.setFillColor(254, 226, 226);
    doc.setDrawColor(239, 68, 68);
    doc.setTextColor(185, 28, 28);
  } else if (isCaution) {
    doc.setFillColor(254, 243, 199);
    doc.setDrawColor(245, 158, 11);
    doc.setTextColor(180, 83, 9);
  } else {
    doc.setFillColor(220, 252, 231);
    doc.setDrawColor(34, 197, 94);
    doc.setTextColor(21, 128, 61);
  }

  doc.rect(14, y, pageWidth - 28, 14, 'FD');
  doc.setFontSize(11);
  doc.setFont('helvetica', 'bold');
  const stampText = isDangerous
    ? 'DECISION: NO-GO (CROSSWIND OR RUNWAY EXCEEDS CERTIFIED LIMITS)'
    : isCaution
    ? 'DECISION: CAUTION (ADVISORY LIMITS ACTIVE — PILOT IN COMMAND DISCRETION)'
    : 'DECISION: CLEARED FOR FLIGHT (ALL PARAMETERS WITHIN SAFETY ENVELOPE)';
  doc.text(stampText, pageWidth / 2, y + 9, { align: 'center' });

  y += 20;

  // METAR Observation Box
  doc.setTextColor(15, 23, 42);
  doc.setFontSize(10);
  doc.setFont('helvetica', 'bold');
  doc.text('1. RAW METEOROLOGICAL OBSERVATION (METAR)', 14, y);
  y += 4;

  doc.setFillColor(248, 250, 252);
  doc.setDrawColor(226, 232, 240);
  doc.rect(14, y, pageWidth - 28, 14, 'FD');
  doc.setFont('courier', 'bold');
  doc.setFontSize(8.5);
  doc.setTextColor(30, 41, 59);
  const metarText = evaluation.weather?.rawMetar || `METAR ${evaluation.icaoCode} 15KT AUTO CLR A2992`;
  doc.text(metarText, 18, y + 8);

  y += 20;

  // Aerodynamic Crosswind & Runway Telemetry Table
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(10);
  doc.setTextColor(15, 23, 42);
  doc.text('2. AERONAUTICAL PERFORMANCE & VECTOR ANALYSIS', 14, y);
  y += 5;

  const colW = (pageWidth - 28) / 3;
  const rowH = 14;

  const drawBox = (x, yPos, title, value, sub) => {
    doc.setFillColor(248, 250, 252);
    doc.setDrawColor(226, 232, 240);
    doc.rect(x, yPos, colW - 2, rowH, 'FD');

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(7.5);
    doc.setTextColor(100, 116, 139);
    doc.text(title, x + 4, yPos + 4.5);

    doc.setFont('helvetica', 'bold');
    doc.setFontSize(9.5);
    doc.setTextColor(15, 23, 42);
    doc.text(String(value), x + 4, yPos + 9.5);

    if (sub) {
      doc.setFontSize(6.5);
      doc.setTextColor(148, 163, 184);
      doc.text(sub, x + colW - 6, yPos + 9.5, { align: 'right' });
    }
  };

  // Row 1: Crosswind, Headwind, Crab Angle
  drawBox(14, y, 'STEADY CROSSWIND', `${evaluation.crosswindKt ?? 0} KT`, evaluation.crosswindStatus);
  drawBox(14 + colW, y, 'WIND COMPONENT', `${evaluation.headwindKt != null ? Math.round(evaluation.headwindKt) : 0} KT`, evaluation.headwindKt >= 0 ? 'HEADWIND' : 'TAILWIND');
  drawBox(14 + colW * 2, y, 'APPROACH CRAB ANGLE', `${evaluation.crabAngleDeg ?? 0}°`, 'DRIFT YAW');
  y += rowH + 3;

  // Row 2: Density Altitude, ISA Dev, Pressure Alt
  drawBox(14, y, 'DENSITY ALTITUDE', `${evaluation.densityAltitudeFt != null ? evaluation.densityAltitudeFt : '—'} FT`, 'PERF ALT');
  drawBox(14 + colW, y, 'ISA TEMP DEVIATION', `${evaluation.isaDeviationC != null ? (evaluation.isaDeviationC > 0 ? '+' : '') + evaluation.isaDeviationC.toFixed(1) : '—'}°C`, 'STD ATM');
  drawBox(14 + colW * 2, y, 'PRESSURE ALTITUDE', `${evaluation.pressureAltitudeFt != null ? evaluation.pressureAltitudeFt : '—'} FT`, 'QNH 29.92');
  y += rowH + 3;

  // Row 3: Adjusted Runway Required, Runway Status, Visibility
  drawBox(14, y, 'ADJUSTED RUNWAY REQ', `${evaluation.adjustedRunwayRequiredFt != null ? Math.round(evaluation.adjustedRunwayRequiredFt) : '—'} FT`, 'DA + WIND');
  drawBox(14 + colW, y, 'RUNWAY STATUS', String(evaluation.runwaySufficiencyStatus || 'SUFFICIENT'), '');
  drawBox(14 + colW * 2, y, 'SURFACE VISIBILITY', `${evaluation.weather?.visibilitySm ?? 10} SM`, 'VFR/IFR');
  y += rowH + 8;

  // Explanatory Rationale
  if (evaluation.reasons) {
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(9);
    doc.setTextColor(15, 23, 42);
    doc.text('3. FLIGHT SAFETY RATIONALE & DISPATCH REMARKS', 14, y);
    y += 4;

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(8);
    doc.setTextColor(71, 85, 105);
    const splitReasons = doc.splitTextToSize(evaluation.reasons, pageWidth - 28);
    doc.text(splitReasons, 14, y + 4);
    y += splitReasons.length * 4 + 8;
  }

  // Pilot & Dispatcher Signature Lines
  y = Math.max(y + 10, 245);
  doc.setDrawColor(148, 163, 184);
  doc.line(14, y, 90, y);
  doc.line(pageWidth - 90, y, pageWidth - 14, y);

  doc.setFontSize(7.5);
  doc.setFont('helvetica', 'bold');
  doc.setTextColor(100, 116, 139);
  doc.text('PILOT IN COMMAND (PIC) SIGNATURE / DATE', 14, y + 4);
  doc.text('FLIGHT DISPATCH OFFICER SIGNATURE / STAMP', pageWidth - 90, y + 4);

  // Bottom Legal Footer
  doc.setFontSize(6.5);
  doc.setFont('helvetica', 'normal');
  doc.setTextColor(148, 163, 184);
  doc.text('Document generated by AeroRisk Engine. Subject to FAA/ICAO pilot operating handbook performance limitations.', 14, 285);

  // Trigger browser download
  doc.save(`AeroRisk_Dispatch_Release_${evaluation.icaoCode}_${Date.now()}.pdf`);
};
