<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:mirguidancepanel="http://www.mycore.de/xslt/mirguidancepanel"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:include href="resource:xslt/default-parameters.xsl" />
  <xsl:include href="xslInclude:functions" />
  <xsl:include href="resource:xslt/mir/guidance-panel/functions/mirguidancepanel.xsl" />

  <xsl:template match="/">

    <results>
      <empty-sequence
        actual="{mirguidancepanel:non-empty-or-else((),'fallback')}"
        expected="fallback" />
      <empty-string
        actual="{mirguidancepanel:non-empty-or-else('','fallback')}"
        expected="fallback" />
      <non-empty-string
        actual="{mirguidancepanel:non-empty-or-else('string','fallback')}"
        expected="string" />
    </results>

  </xsl:template>

</xsl:stylesheet>
