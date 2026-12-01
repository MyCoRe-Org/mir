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
        actual="{mirguidancepanel:rel-path-segment(())}"
        expected="" />
      <empty-path
        actual="{mirguidancepanel:rel-path-segment('')}"
        expected="" />
      <single-slash
        actual="{mirguidancepanel:rel-path-segment('/')}"
        expected="" />
      <no-slash
        actual="{mirguidancepanel:rel-path-segment('foo')}"
        expected="foo/" />
      <leading-slashs
        actual="{mirguidancepanel:rel-path-segment('/foo')}"
        expected="foo/" />
      <trailing-slash
        actual="{mirguidancepanel:rel-path-segment('foo/')}"
        expected="foo/" />
      <leading-and-trailing-slash
        actual="{mirguidancepanel:rel-path-segment('/foo/')}"
        expected="foo/" />
    </results>

  </xsl:template>

</xsl:stylesheet>
