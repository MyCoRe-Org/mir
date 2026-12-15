import { SearchSettings } from './SearchSettings';
import {
  Geographic,
  Name,
  NameIdentifier,
  RoleTerm,
  TitleInfo,
  Topic,
} from '../Subject';
import {
  SearchProvider,
  SearchResult,
  SearchResultInfo,
} from './SearchProvider';
import { i18n } from '../I18N';

interface LobidGndMember {
  id: string;
  type: string[];
  preferredName: string;
  gndIdentifier?: string;
  dateOfEstablishment?: string[];
  dateOfBirth?: string[];
  dateOfDeath?: string[];
  sameAs?: Array<{ id?: string }>;
  professionOrOccupation?: Array<{ id?: string; label?: string }>;
  variantName?: string[];
  homepage?: Array<{ id: string; label: string }>;
  biographicalOrHistoricalInformation?: string[];
}

interface LobidGndResponse {
  member: LobidGndMember[];
}

const VIAF_ID_PREFIX_1 = 'http://viaf.org/viaf/';
const VIAF_ID_PREFIX_2 = 'https://viaf.org/viaf/';

export class LobidSearchProvider extends SearchProvider {
  private readonly configuredBaseUrl?: string;

  constructor(config?: { baseUrl?: string }) {
    super();
    this.configuredBaseUrl = config?.baseUrl || window.lobidGNDSearchURL;
  }

  protected settingsToQuery(settings: SearchSettings): string {
    const query = [];

    if (settings.searchPersons) {
      query.push('type:Person');
    }

    if (settings.searchInstitution) {
      query.push('type:CorporateBody');
    }

    if (settings.searchConference) {
      query.push('type:ConferenceOrEvent');
    }

    if (settings.searchPlace) {
      query.push('type:PlaceOrGeographicName');
    }

    if (settings.searchTopic) {
      query.push('type:SubjectHeading');
    }

    if (settings.searchTitle) {
      query.push('type:Work');
    }

    if (settings.searchFamily) {
      query.push('type:Family');
    }

    return query.join(' OR ');
  }

  async search(
    searchTerm: string,
    settings: SearchSettings
  ): Promise<Array<SearchResult>> {
    const result: Array<SearchResult> = [];

    const filterQuery = this.settingsToQuery(settings);
    if (filterQuery.trim().length === 0) {
      return [];
    }

    try {
      if (!this.configuredBaseUrl) {
        throw new Error('MIR.Lobid.GND.Search.URL is not set');
      }
      const url = new URL(this.configuredBaseUrl, window.location.href);
      url.searchParams.append('q', searchTerm);
      url.searchParams.append('filter', filterQuery);
      url.searchParams.append('format', 'json');
      url.searchParams.append('size', '30');

      const response = await fetch(url.toString());
      if (!response.ok) {
        throw new Error(`HTTP ${response.status} ${response.statusText}`);
      }
      const json: LobidGndResponse = await response.json();
      for (const member of json.member) {
        const memberResult = await this.handleMember(member);
        if (memberResult != null) {
          result.push(memberResult);
        }
      }
    } catch (e) {
      console.error('Error fetching or parsing search results:', e);
      throw e;
    }

    return result;
  }

  protected async handleMember(
    member: LobidGndMember
  ): Promise<SearchResult | null> {
    if (member.type.indexOf('CorporateBody') > -1) {
      return await this.handleCorporateBody(member);
    }

    if (member.type.indexOf('Person') > -1) {
      return await this.handlePerson(member);
    }

    if (member.type.indexOf('Family') > -1) {
      return await this.handleFamily(member);
    }

    if (member.type.indexOf('ConferenceOrEvent') > -1) {
      return await this.handleConference(member);
    }

    if (member.type.indexOf('PlaceOrGeographicName') > -1) {
      return await this.handlePlace(member);
    }

    if (member.type.indexOf('SubjectHeading') > -1) {
      return await this.handleTopic(member);
    }

    if (member.type.indexOf('Work') > -1) {
      return await this.handleTitle(member);
    }

    return null;
  }

  protected async handleCorporateBody(
    member: LobidGndMember
  ): Promise<SearchResult | null> {
    const result: Name = {
      type: 'Name',
      nameType: 'corporate',
      displayForm: member.preferredName,
      nameIdentifier: [] as NameIdentifier[],
      role: [] as Array<RoleTerm>,
      affiliation: [] as Array<string>,
      nameParts: [],
      valueURI: member.id,
      authority: 'gnd',
    };

    const searchResult = {
      id: member.id,
      result,
      info: [] as Array<SearchResultInfo>,
    };

    if (member.gndIdentifier !== undefined) {
      searchResult.result.nameIdentifier.push({
        type: 'gnd',
        text: member.gndIdentifier,
      });
    }

    if (member.dateOfEstablishment !== undefined) {
      searchResult.info.push({
        id: this.generateID(),
        type: 'string',
        label: await i18n(
          'mir.editor.subject.provider.corporateBody.dateOfEstablishment'
        ),
        value: member.dateOfEstablishment.join(', '),
      });
    }

    await this.addGNDLink(member, searchResult.info);

    return searchResult;
  }

  protected async handlePerson(
    member: LobidGndMember
  ): Promise<SearchResult | null> {
    const result: Name = {
      type: 'Name',
      nameType: 'personal',
      displayForm: member.preferredName,
      nameIdentifier: [] as NameIdentifier[],
      role: [] as Array<RoleTerm>,
      affiliation: [] as Array<string>,
      nameParts: [],
      valueURI: member.id,
      authority: 'gnd',
    };

    const searchResult = {
      id: member.id,
      result,
      info: [] as Array<SearchResultInfo>,
    };

    if (member.gndIdentifier !== undefined) {
      searchResult.result.nameIdentifier.push({
        type: 'gnd',
        text: member.gndIdentifier,
      });
    }

    if (member.dateOfBirth !== undefined) {
      searchResult.info.push({
        id: this.generateID(),
        type: 'string',
        label: await i18n('mir.editor.subject.provider.person.dateOfBirth'),
        value: member.dateOfBirth.join(', '),
      });
    }

    if (member.dateOfDeath !== undefined) {
      searchResult.info.push({
        id: this.generateID(),
        type: 'string',
        label: await i18n('mir.editor.subject.provider.person.dateOfDeath'),
        value: member.dateOfDeath.join(', '),
      });
    }

    for (const sameAs of member.sameAs ?? []) {
      if (sameAs.id !== undefined) {
        if (sameAs.id.indexOf(VIAF_ID_PREFIX_1) == 0) {
          const id = {
            type: 'viaf',
            text: sameAs.id.substring(VIAF_ID_PREFIX_1.length),
          };
          searchResult.result.nameIdentifier.push(id);
        } else if (sameAs.id.indexOf(VIAF_ID_PREFIX_2) == 0) {
          const id = {
            type: 'viaf',
            text: sameAs.id.substring(VIAF_ID_PREFIX_2.length),
          };
          searchResult.result.nameIdentifier.push(id);
        }
      }
    }
    await this.addVariantName(member, searchResult.info);

    const professionCollector: string[] = [];
    for (const profession of member.professionOrOccupation ?? []) {
      if (profession.label !== undefined) {
        professionCollector.push(profession.label);
      }
    }
    if (professionCollector.length > 0) {
      searchResult.info.push({
        label: await i18n('mir.editor.subject.provider.person.profession'),
        value: professionCollector.join(', '),
        id: this.generateID(),
        type: 'string',
      });
    }
    await this.addWebsiteIfPresent(member, searchResult.info);
    await this.addGNDLink(member, searchResult.info);

    return searchResult;
  }

  protected async addVariantName(
    member: LobidGndMember,
    info: Array<SearchResultInfo>
  ) {
    if (member.variantName !== undefined) {
      info.push({
        id: this.generateID(),
        type: 'string',
        label: await i18n('mir.editor.subject.provider.variantName'),
        value: member.variantName.join(', '),
      });
    }
  }

  protected async addWebsiteIfPresent(
    member: LobidGndMember,
    info: Array<SearchResultInfo>
  ) {
    if (member.homepage !== undefined) {
      const urls = member.homepage.map(hp => hp.id);
      for (let i = 0; i < urls.length; i++) {
        const url: string = urls[i];
        info.push({
          id: this.generateID(),
          type: 'url',
          label: await i18n('mir.editor.subject.provider.website'),
          value: url,
        });
      }
    }
  }

  protected async addGNDLink(
    member: LobidGndMember,
    info: Array<SearchResultInfo>
  ) {
    if ('id' in member) {
      info.push({
        id: this.generateID(),
        type: 'url',
        label: await i18n('mir.editor.subject.provider.gndLink'),
        value: member.id,
      });
    }
  }

  protected async handleConference(member: LobidGndMember) {
    const conference = await this.handleCorporateBody(member);
    if (conference == null) {
      return null;
    }

    (conference.result as Name).nameType = 'conference';
    return conference;
  }

  protected async handlePlace(member: LobidGndMember) {
    const result: Geographic = {
      type: 'Geographic',
      text: member.preferredName,
      valueURI: member.id,
      authority: 'gnd',
    };

    const searchResult = {
      id: this.generateID(),
      result,
      info: [] as Array<SearchResultInfo>,
    };

    await this.addWebsiteIfPresent(member, searchResult.info);
    await this.addVariantName(member, searchResult.info);

    if (
      member.biographicalOrHistoricalInformation !== undefined &&
      member.biographicalOrHistoricalInformation.length > 0
    ) {
      for (const bio of member.biographicalOrHistoricalInformation) {
        searchResult.info.push({
          id: this.generateID(),
          type: 'string',
          label: await i18n(
            'mir.editor.subject.provider.place.biographicalOrHistoricalInformation'
          ),
          value: bio,
        });
      }
    }

    await this.addGNDLink(member, searchResult.info);

    return searchResult;
  }

  protected async handleTopic(member: LobidGndMember) {
    const result: Topic = {
      type: 'Topic',
      text: member.preferredName,
      valueURI: member.id,
      authority: 'gnd',
    };

    return {
      id: this.generateID(),
      result,
      info: [] as Array<SearchResultInfo>,
    };
  }

  protected async handleFamily(member: LobidGndMember) {
    const handlePerson = await this.handlePerson(member);
    if (handlePerson == null) {
      return null;
    }

    (handlePerson.result as Name).nameType = 'family';

    return handlePerson;
  }

  protected async handleTitle(member: LobidGndMember) {
    const result: TitleInfo = {
      type: 'TitleInfo',
      title: [member.preferredName],
      subTitle: [],
      partNumber: [],
      partName: [],
      nonSort: [],
      authority: 'gnd',
      valueURI: member.id,
    };

    const searchResult = {
      id: this.generateID(),
      result,
      info: [] as Array<SearchResultInfo>,
    };

    await this.addVariantName(member, searchResult.info);
    await this.addWebsiteIfPresent(member, searchResult.info);

    return searchResult;
  }
}
