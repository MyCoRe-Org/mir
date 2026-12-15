import { afterEach, beforeEach, describe, expect, test, vi } from 'vitest';
import { ViafSearchProvider } from './ViafSearchProvider';

vi.mock('./I18N', () => ({
  i18n: vi.fn(async (key: string) => `label:${key}`),
}));

describe('ViafSearchProvider', () => {
  const fetchMock = vi.fn();

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock);
  });

  afterEach(() => {
    fetchMock.mockReset();
    vi.unstubAllGlobals();
  });

  test('requests the AutoSuggest API', async () => {
    fetchMock.mockResolvedValue({ json: async () => ({ result: null }) });

    expect(await new ViafSearchProvider().searchPerson('Goethe')).toEqual([]);
    expect(fetchMock).toHaveBeenCalledWith(
      'https://viaf.org/viaf/AutoSuggest?query=Goethe',
      { method: 'GET', headers: { Accept: 'application/json' } }
    );
  });

  test('maps personal names', async () => {
    const results = await new ViafSearchProvider().processData({
      result: [
        {
          displayForm: 'Goethe, Johann Wolfgang von, 1749-1832',
          nametype: 'personal',
          viafid: '24602065',
          dnb: '118540238',
          lc: 'n79003362',
        },
        {
          displayForm: 'Goethe-Institut',
          nametype: 'corporate',
          viafid: '1',
        },
        {
          displayForm: 'Goethe',
          nametype: 'personal',
          selibre: '123',
        },
      ],
    });

    expect(results).toEqual([
      {
        id: expect.any(String),
        displayForm: 'Goethe',
        identifier: [
          { type: 'viaf', value: '24602065' },
          { type: 'gnd', value: '118540238' },
          { type: 'loc', value: 'n79003362' },
        ],
        metadata: [
          {
            id: expect.any(String),
            label: 'label:mir.namePart.other',
            value: ' Johann Wolfgang von, 1749-1832',
          },
        ],
        person: true,
      },
      {
        id: expect.any(String),
        displayForm: 'Goethe',
        identifier: [{ type: 'selibre', value: '123' }],
        metadata: [],
        person: true,
      },
    ]);
  });
});
