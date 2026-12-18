<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="3.0"
  xmlns:mcracl="http://www.mycore.de/xslt/acl"
  xmlns:mcrclassification="http://www.mycore.de/xslt/classification"
  xmlns:mcrderivate="http://www.mycore.de/xslt/derivate"
  xmlns:mcri18n="http://www.mycore.de/xslt/i18n"
  xmlns:mirstrutils="http://www.mycore.de/xslt/mirstrutils"
  xmlns:mirmods="http://www.mycore.de/xslt/mirmods"
  xmlns:mirobject="http://www.mycore.de/xslt/mirobject"
  xmlns:mods="http://www.loc.gov/mods/v3"
  xmlns:xlink="http://www.w3.org/1999/xlink"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  exclude-result-prefixes="#all">

  <xsl:import href="xslImport:modsmeta:mir/object-page/boxes/collapse-files.xsl" />
  <xsl:import href="resource:xslt/mir/object-page/boxes/derivate-actions/helpers.xsl" />
  <xsl:include href="xslInclude:derivateactions" />
  <xsl:param name="MIR.NotFullAccessInfo.Genres" />
  <xsl:param name="MIR.FileBrowser.FilesPerPage" />
  <xsl:template match="/">
    <xsl:variable name="loginURL" select="$LoginDetourURL" />
    <xsl:variable name="genres" select="mirmods:genres(mirobject:mods(mycoreobject))" />

    <xsl:choose>
      <xsl:when test="mcracl:check-permission(mycoreobject/@ID, 'read')">
        <xsl:variable name="objID" select="mycoreobject/@ID" />
        <div id="mir-collapse-files">
          <xsl:choose>
            <xsl:when test="mycoreobject/structure/derobjects/derobject and not(mycoreobject/structure/derobjects/derobject[mcracl:check-permission(@xlink:href, 'read')])">
              <div id="mir-access-restricted">
                <h3>
                  <xsl:value-of select="mcri18n:translate('metadata.files.file')" />
                </h3>
                <div class="alert alert-warning" role="alert">
                  <xsl:variable name="embargoDate" select="document(concat('callJava:org.mycore.mods.MCRMODSEmbargoUtils:getEmbargo:',mycoreobject/@ID))" />
                  <xsl:choose>
                    <xsl:when test="string-length($embargoDate)&gt;0">
                      <!-- embargo is active for guest user -->
                      <xsl:value-of select="mcri18n:translate-with-params('component.mods.metaData.dictionary.accessCondition.embargo.available',$embargoDate)" />
                    </xsl:when>
                    <xsl:when test="mycoreobject/metadata/def.modsContainer/modsContainer/mods:mods/mods:accessCondition[@type='restriction on access'][substring-after(@xlink:href,'#')='intern']">
                      <xsl:variable name="message" select="mcri18n:translate-with-params('mir.derivate.no_access.intern', mirstrutils:escape-xml($loginURL))" />
                      <xsl:try>
                        <xsl:copy-of select="parse-xml-fragment($message)/node()" />
                        <xsl:catch>
                          <xsl:value-of select="$message" />
                        </xsl:catch>
                      </xsl:try>
                    </xsl:when>
                    <xsl:when test="mycoreobject/metadata/def.modsContainer/modsContainer/mods:mods/mods:accessCondition[@type='restriction on access'][substring-after(@xlink:href,'#')='ipAddressRange']">
                      <xsl:value-of select="mcri18n:translate('mir.derivate.no_access.ipAddressRange')" />
                    </xsl:when>
                    <xsl:otherwise>
                      <xsl:value-of select="mcri18n:translate('mir.derivate.no_access')" />
                    </xsl:otherwise>
                  </xsl:choose>
                </div>
              </div>
            </xsl:when>
            <xsl:otherwise>
              <xsl:if test="contains($MIR.NotFullAccessInfo.Genres, $mods-type)">
                <xsl:if test="count(mycoreobject/structure/derobjects/derobject) &gt; count(mycoreobject/structure/derobjects/derobject[mcracl:check-permission(@xlink:href, 'read')])">
                  <div class="alert alert-warning" role="alert">
                    <xsl:value-of select="mcri18n:translate('mir.derivate.not_full_access')" />
                  </div>
                </xsl:if>
              </xsl:if>
              <xsl:for-each select="mycoreobject/structure/derobjects/derobject[mcracl:check-permission(@xlink:href, 'read')]">
                <xsl:variable name="derId" select="@xlink:href" />
                <xsl:variable name="derivateXML" select="document(concat('mcrobject:',$derId))" />
                <xsl:variable name="derivateType" select="($derivateXML/mycorederivate/derivate/classifications/classification[@classid='derivate_types']/@categid)[1]" />
                <xsl:variable name="derivateDisplayed" select="mcrderivate:is-display-enabled(@xlink:href, 'show-file-area')" />
                <xsl:if test="$derivateDisplayed or mcracl:check-permission($derId, 'writedb')">
                  <div id="files{@xlink:href}" class="file_box">
                    <div class="row header">
                      <div class="col-12">
                        <div class="headline">
                          <div class="title">
                            <a class="btn btn-primary btn-sm file_toggle dropdown-toggle" data-bs-toggle="collapse" href="#collapse{@xlink:href}" aria-expanded="false" aria-controls="collapse{@xlink:href}">
                              <span>
                                <xsl:choose>
                                  <xsl:when test="$derivateXML//titles/title[@xml:lang=$CurrentLang]">
                                    <xsl:value-of select="$derivateXML//titles/title[@xml:lang=$CurrentLang]" />
                                  </xsl:when>
                                  <xsl:when test="string-length($derivateType)!=0">
                                    <xsl:value-of select="mcrclassification:current-label-text(mcrclassification:category('derivate_types',$derivateType))" />
                                  </xsl:when>
                                  <xsl:otherwise>
                                    <xsl:value-of select="mcri18n:translate('metadata.files.file')" />
                                  </xsl:otherwise>
                                </xsl:choose>
                              </span>
                              <xsl:if test="position() > 1">
                                <span class="set_number">
                                  <xsl:value-of select="position()" />
                                </span>
                              </xsl:if>
                            </a>
                          </div>
                          <xsl:call-template name="derivate-actions">
                            <xsl:with-param name="derivate" select="." />
                            <xsl:with-param name="object-id" select="string($objID)" />
                            <xsl:with-param name="genres" select="$genres" />
                          </xsl:call-template>
                          <div class="clearfix" />
                        </div>
                      </div>
                    </div>
                    <xsl:choose>
                      <xsl:when test="mcracl:check-permission(@xlink:href, 'read')">
                        <xsl:variable name="maindoc" select="$derivateXML/mycorederivate/derivate/internals/internal/@maindoc" />
                        <div class="file_box_files" data-objID="{$objID}" data-deriID="{$derId}" data-mainDoc="{$maindoc}" data-writedb="{mcracl:check-permission($derId,'writedb')}" data-deletedb="{mcracl:check-permission($derId,'deletedb')}" data-numperpage="{$MIR.FileBrowser.FilesPerPage}">
                          <xsl:if test="mcracl:check-permission($derId,'read')">
                            <xsl:attribute name="data-jwt">
                              <xsl:value-of select="'required'" />
                            </xsl:attribute>
                          </xsl:if>
                          <div class="filelist-loading">
                            <div class="bounce1"></div>
                            <div class="bounce2"></div>
                            <div class="bounce3"></div>
                          </div>
                        </div>
                        <noscript>
                          <br />
                          <a href="{$ServletsBaseURL}MCRFileNodeServlet/{$derId}/">
                            <xsl:value-of select="mcri18n:translate('metadata.files.toDerivate')" />
                          </a>
                        </noscript>
                      </xsl:when>
                      <xsl:otherwise>
                        <div id="collapse{@xlink:href}" class="row body collapse show">
                          <div class="col-12">
                            <xsl:value-of select="mcri18n:translate('mir.derivate.no_access')" />
                          </div>
                        </div>
                      </xsl:otherwise>
                    </xsl:choose>
                  </div>
                </xsl:if>
              </xsl:for-each>
            </xsl:otherwise>
          </xsl:choose>
        </div>
      </xsl:when>
      <xsl:otherwise>
        <xsl:comment>
          <xsl:value-of select="'mir-collapse-files: no &quot;view&quot; permission'" />
        </xsl:comment>
      </xsl:otherwise>
    </xsl:choose>
    <xsl:apply-imports />
  </xsl:template>
</xsl:stylesheet>
