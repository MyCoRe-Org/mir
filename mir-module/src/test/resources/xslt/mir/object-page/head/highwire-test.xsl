<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:include href="resource:xslt/default-parameters.xsl" />
  <xsl:include href="xslInclude:functions" />
  <xsl:include href="resource:xslt/mir/object-page/head/highwire.xsl" />

  <xsl:template match="/">
    <result>
      <xsl:apply-templates select="//derobject" mode="highwire" />
    </result>
  </xsl:template>

</xsl:stylesheet>
