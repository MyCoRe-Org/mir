import { afterEach, beforeEach, describe, expect, test, vi } from 'vitest';
import { DanteSearchProvider } from './DanteSearchProvider';
import { SearchSettings } from './SearchSettings';

vi.mock('../I18N', () => ({
  i18n: vi.fn(async (key: string) =>
    key.endsWith('.missing') ? key : `label:${key}`
  ),
}));

const settings: SearchSettings = {
  searchPersons: false,
  searchInstitution: false,
  searchConference: false,
  searchFamily: false,
  searchPlace: false,
  searchTopic: true,
  searchTitle: false,
};

describe('DanteSearchProvider', () => {
  const fetchMock = vi.fn();

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock);
    window.currentLang = 'de';
  });

  afterEach(() => {
    fetchMock.mockReset();
    vi.unstubAllGlobals();
  });

  const createProvider = () =>
    new DanteSearchProvider({
      baseUrl: 'https://dante.example/search',
      vocabulary: 'bk|ddc',
      keys: 'uri,notation,altLabel,scopeNote,missing',
    });

  const search = async (concepts: unknown[]) => {
    fetchMock.mockResolvedValue({
      ok: true,
      json: async () => concepts,
    });
    return createProvider().search('Wort', settings);
  };

  test('requires a vocabulary', () => {
    expect(() => new DanteSearchProvider({})).toThrow(
      'DanteSearchProvider requires a vocabulary.'
    );
    expect(() => new DanteSearchProvider({ vocabulary: ' | ' })).toThrow(
      'DanteSearchProvider requires a vocabulary.'
    );
  });

  test('builds the request', async () => {
    await search([]);

    const url = new URL(fetchMock.mock.calls[0][0]);
    expect(url.origin + url.pathname).toBe('https://dante.example/search');
    expect(url.searchParams.get('voc')).toBe('bk|ddc');
    expect(url.searchParams.get('query')).toBe('Wort');
    expect(url.searchParams.get('limit')).toBe('30');
  });

  test('does not search without topics', async () => {
    expect(
      await createProvider().search('Wort', { ...settings, searchTopic: false })
    ).toEqual([]);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  test('maps concepts', async () => {
    const results = await search([
      {
        uri: 'http://uri.gbv.de/terminology/bk/12.34',
        prefLabel: { de: 'Wort', en: 'word' },
        inScheme: [{ notation: ['bk'] }],
        notation: ['12.34'],
        altLabel: { de: ['Begriff', 'Ausdruck'] },
        scopeNote: [{ prefLabel: { en: 'Note' } }, { uri: 'http://note' }],
        missing: 'ignored',
      },
      {
        uri: 'http://dewey.info/class/500',
        prefLabel: 'Naturwissenschaften',
        inScheme: [{ notation: 'ddc' }],
        notation: 'null',
      },
      {
        uri: 'http://dewey.info/class/600',
        prefLabel: { fr: 'Technique' },
        inScheme: [{ notation: 'ddc' }],
      },
      {
        uri: 'http://dewey.info/class/700',
        inScheme: [{ notation: 'ddc' }],
      },
      {
        uri: 'http://other.example/1',
        prefLabel: 'Andere',
        inScheme: [{ notation: 'other' }],
      },
      { prefLabel: 'Ohne URI', inScheme: [{ notation: 'bk' }] },
      null,
    ]);

    const uriInfo = (value: string) => ({
      id: expect.any(String),
      label: 'label:mir.editor.subject.provider.uri',
      type: 'url',
      value,
    });
    const stringInfo = (key: string, value: string) => ({
      id: expect.any(String),
      label: `label:mir.editor.subject.provider.${key}`,
      type: 'string',
      value,
    });

    expect(results).toEqual([
      {
        id: 'http://uri.gbv.de/terminology/bk/12.34',
        result: {
          type: 'Topic',
          text: 'Wort',
          valueURI: 'http://uri.gbv.de/terminology/bk/12.34',
          authority: 'bk',
        },
        info: [
          uriInfo('http://uri.gbv.de/terminology/bk/12.34'),
          stringInfo('notation', '12.34'),
          stringInfo('altLabel', 'Begriff, Ausdruck'),
          stringInfo('scopeNote', 'Note, http://note'),
        ],
      },
      {
        id: 'http://dewey.info/class/500',
        result: {
          type: 'Topic',
          text: 'Naturwissenschaften',
          valueURI: 'http://dewey.info/class/500',
          authority: 'ddc',
        },
        info: [uriInfo('http://dewey.info/class/500')],
      },
      {
        id: 'http://dewey.info/class/600',
        result: {
          type: 'Topic',
          text: 'Technique',
          valueURI: 'http://dewey.info/class/600',
          authority: 'ddc',
        },
        info: [uriInfo('http://dewey.info/class/600')],
      },
      {
        id: 'http://dewey.info/class/700',
        result: {
          type: 'Topic',
          text: 'http://dewey.info/class/700',
          valueURI: 'http://dewey.info/class/700',
          authority: 'ddc',
        },
        info: [uriInfo('http://dewey.info/class/700')],
      },
    ]);
  });
});
