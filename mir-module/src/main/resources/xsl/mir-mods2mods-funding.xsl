<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:mods="http://www.loc.gov/mods/v3" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:template match="mods:extension[@type='datacite-funding']" mode="mods2mods">
    <xsl:copy-of select="." />
  </xsl:template>
</xsl:stylesheet>
