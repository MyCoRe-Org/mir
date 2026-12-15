import { afterEach, beforeEach, describe, expect, test, vi } from 'vitest';
import { LobidSearchProvider } from './LobidSearchProvider';
import { SearchSettings } from './SearchSettings';

vi.mock('../I18N', () => ({
  i18n: vi.fn(async (key: string) => key),
}));

const allSettings: SearchSettings = {
  searchPersons: true,
  searchInstitution: true,
  searchConference: true,
  searchFamily: true,
  searchPlace: true,
  searchTopic: true,
  searchTitle: true,
};

const noSettings: SearchSettings = {
  searchPersons: false,
  searchInstitution: false,
  searchConference: false,
  searchFamily: false,
  searchPlace: false,
  searchTopic: false,
  searchTitle: false,
};

const person = {
  id: 'https://d-nb.info/gnd/118540238',
  type: ['AuthorityResource', 'Person', 'DifferentiatedPerson'],
  preferredName: 'Goethe, Johann Wolfgang von',
  gndIdentifier: '118540238',
  dateOfBirth: ['1749-08-28'],
  dateOfDeath: ['1832-03-22'],
  sameAs: [
    { id: 'http://viaf.org/viaf/24602065' },
    { id: 'https://viaf.org/viaf/12345' },
    { id: 'https://www.wikidata.org/entity/Q5879' },
    {},
  ],
  professionOrOccupation: [
    { id: 'https://d-nb.info/gnd/4053309-8', label: 'Schriftsteller' },
    { id: 'https://d-nb.info/gnd/4040841-3' },
  ],
  variantName: ['Goethe, J. W.', 'Göthe, Johann Wolfgang'],
  homepage: [{ id: 'https://goethe.example', label: 'Homepage' }],
};

const corporateBody = {
  id: 'https://d-nb.info/gnd/2008995-0',
  type: ['AuthorityResource', 'CorporateBody'],
  preferredName: 'Bundesrepublik Deutschland',
  gndIdentifier: '2008995-0',
  dateOfEstablishment: ['1949'],
};

const conference = {
  id: 'https://d-nb.info/gnd/1234567-8',
  type: ['AuthorityResource', 'ConferenceOrEvent'],
  preferredName: 'Konferenz',
};

const family = {
  id: 'https://d-nb.info/gnd/118811-1',
  type: ['AuthorityResource', 'Family'],
  preferredName: 'Familie Mann',
};

const place = {
  id: 'https://d-nb.info/gnd/4005728-8',
  type: ['AuthorityResource', 'PlaceOrGeographicName'],
  preferredName: 'Berlin',
  variantName: ['Berolinum'],
  biographicalOrHistoricalInformation: ['Hauptstadt'],
};

const topic = {
  id: 'https://d-nb.info/gnd/4066399-1',
  type: ['AuthorityResource', 'SubjectHeading'],
  preferredName: 'Wirtschaft',
};

const work = {
  id: 'https://d-nb.info/gnd/4099149-0',
  type: ['AuthorityResource', 'Work'],
  preferredName: 'Faust',
};

const unknown = {
  id: 'https://d-nb.info/gnd/0',
  type: ['AuthorityResource'],
  preferredName: 'Unbekannt',
};

const info = (
  label: string,
  value: string,
  type: 'string' | 'url' = 'string'
) => ({
  id: expect.any(String),
  label,
  type,
  value,
});

describe('LobidSearchProvider', () => {
  const fetchMock = vi.fn();

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock);
  });

  afterEach(() => {
    fetchMock.mockReset();
    vi.unstubAllGlobals();
  });

  const search = async (member: unknown[]) => {
    fetchMock.mockResolvedValue({
      ok: true,
      json: async () => ({ member }),
    });
    const provider = new LobidSearchProvider({
      baseUrl: 'https://lobid.example/gnd/search',
    });
    return provider.search('Goethe', allSettings);
  };

  test('builds the request from the settings', async () => {
    await search([]);

    const url = new URL(fetchMock.mock.calls[0][0]);
    expect(url.origin + url.pathname).toBe('https://lobid.example/gnd/search');
    expect(url.searchParams.get('q')).toBe('Goethe');
    expect(url.searchParams.get('filter')).toBe(
      'type:Person OR type:CorporateBody OR type:ConferenceOrEvent OR ' +
        'type:PlaceOrGeographicName OR type:SubjectHeading OR type:Work OR ' +
        'type:Family'
    );
    expect(url.searchParams.get('format')).toBe('json');
    expect(url.searchParams.get('size')).toBe('30');
  });

  test('does not search without enabled types', async () => {
    const provider = new LobidSearchProvider({
      baseUrl: 'https://lobid.example/gnd/search',
    });

    expect(await provider.search('Goethe', noSettings)).toEqual([]);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  test('fails on HTTP errors', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => undefined);
    fetchMock.mockResolvedValue({
      ok: false,
      status: 500,
      statusText: 'Internal Server Error',
    });
    const provider = new LobidSearchProvider({
      baseUrl: 'https://lobid.example/gnd/search',
    });

    await expect(provider.search('Goethe', allSettings)).rejects.toThrow(
      'HTTP 500 Internal Server Error'
    );
  });

  test('maps persons', async () => {
    expect(await search([person])).toEqual([
      {
        id: person.id,
        result: {
          type: 'Name',
          nameType: 'personal',
          displayForm: 'Goethe, Johann Wolfgang von',
          nameIdentifier: [
            { type: 'gnd', text: '118540238' },
            { type: 'viaf', text: '24602065' },
            { type: 'viaf', text: '12345' },
          ],
          role: [],
          affiliation: [],
          nameParts: [],
          valueURI: person.id,
          authority: 'gnd',
        },
        info: [
          info('mir.editor.subject.provider.person.dateOfBirth', '1749-08-28'),
          info('mir.editor.subject.provider.person.dateOfDeath', '1832-03-22'),
          info(
            'mir.editor.subject.provider.variantName',
            'Goethe, J. W., Göthe, Johann Wolfgang'
          ),
          info(
            'mir.editor.subject.provider.person.profession',
            'Schriftsteller'
          ),
          info(
            'mir.editor.subject.provider.website',
            'https://goethe.example',
            'url'
          ),
          info('mir.editor.subject.provider.gndLink', person.id, 'url'),
        ],
      },
    ]);
  });

  test('maps families', async () => {
    const [result] = await search([family]);

    expect(result.result).toMatchObject({
      type: 'Name',
      nameType: 'family',
      displayForm: 'Familie Mann',
      nameIdentifier: [],
    });
  });

  test('maps corporate bodies', async () => {
    expect(await search([corporateBody])).toEqual([
      {
        id: corporateBody.id,
        result: {
          type: 'Name',
          nameType: 'corporate',
          displayForm: 'Bundesrepublik Deutschland',
          nameIdentifier: [{ type: 'gnd', text: '2008995-0' }],
          role: [],
          affiliation: [],
          nameParts: [],
          valueURI: corporateBody.id,
          authority: 'gnd',
        },
        info: [
          info(
            'mir.editor.subject.provider.corporateBody.dateOfEstablishment',
            '1949'
          ),
          info('mir.editor.subject.provider.gndLink', corporateBody.id, 'url'),
        ],
      },
    ]);
  });

  test('maps conferences', async () => {
    const [result] = await search([conference]);

    expect(result.result).toMatchObject({
      type: 'Name',
      nameType: 'conference',
      displayForm: 'Konferenz',
    });
  });

  test('maps places', async () => {
    expect(await search([place])).toEqual([
      {
        id: expect.any(String),
        result: {
          type: 'Geographic',
          text: 'Berlin',
          valueURI: place.id,
          authority: 'gnd',
        },
        info: [
          info('mir.editor.subject.provider.variantName', 'Berolinum'),
          info(
            'mir.editor.subject.provider.place.biographicalOrHistoricalInformation',
            'Hauptstadt'
          ),
          info('mir.editor.subject.provider.gndLink', place.id, 'url'),
        ],
      },
    ]);
  });

  test('maps topics and works and skips unknown types', async () => {
    expect(await search([topic, work, unknown])).toEqual([
      {
        id: expect.any(String),
        result: {
          type: 'Topic',
          text: 'Wirtschaft',
          valueURI: topic.id,
          authority: 'gnd',
        },
        info: [],
      },
      {
        id: expect.any(String),
        result: {
          type: 'TitleInfo',
          title: ['Faust'],
          subTitle: [],
          partNumber: [],
          partName: [],
          nonSort: [],
          authority: 'gnd',
          valueURI: work.id,
        },
        info: [],
      },
    ]);
  });
});
