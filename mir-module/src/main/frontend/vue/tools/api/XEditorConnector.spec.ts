import { afterEach, beforeEach, describe, expect, test, vi } from 'vitest';
import { possibleTypes, retrieveSettings } from './XEditorConnector';

const createRoot = (attributes: Record<string, string>): HTMLElement => {
  const container = document.createElement('div');
  Object.entries(attributes).forEach(([name, value]) =>
    container.setAttribute(name, value)
  );
  const root = document.createElement('div');
  container.appendChild(root);
  return root;
};

describe('retrieveSettings', () => {
  let warn: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    warn = vi.spyOn(console, 'warn').mockImplementation(() => undefined);
  });

  afterEach(() => {
    warn.mockRestore();
  });

  test('uses defaults without attributes', () => {
    const settings = retrieveSettings(createRoot({}));

    expect(settings).toEqual({
      searchFilterDefault: [...possibleTypes],
      searchable: [...possibleTypes],
      editor: [...possibleTypes],
      admin: false,
      required: false,
      providers: [{ id: 'lobid', type: 'lobid', label: 'Lobid', config: {} }],
    });
  });

  test('filters unknown and empty types', () => {
    const settings = retrieveSettings(
      createRoot({
        'data-editor': 'Topic,Person,,Unknown',
        'data-searchable': 'Geographic,Foo',
        'data-search-filter-default': 'Topic,Bar',
      })
    );

    expect(settings.editor).toEqual(['Topic', 'Person']);
    expect(settings.searchable).toEqual(['Geographic']);
    expect(settings.searchFilterDefault).toEqual(['Topic']);
    expect(warn).toHaveBeenCalledWith('Unknown type Unknown in editor list');
    expect(warn).toHaveBeenCalledWith('Unknown type Foo in searchable list');
    expect(warn).toHaveBeenCalledWith(
      'Unknown type Bar in searchFilterDefault list'
    );
  });

  test('reads admin values', () => {
    expect(retrieveSettings(createRoot({ 'data-admin': 'true' })).admin).toBe(
      true
    );
    expect(retrieveSettings(createRoot({ 'data-admin': 'false' })).admin).toBe(
      false
    );
    expect(
      retrieveSettings(createRoot({ 'data-admin': 'geographicPair' })).admin
    ).toBe('geographicPair');
    expect(() =>
      retrieveSettings(createRoot({ 'data-admin': 'maybe' }))
    ).toThrow('Unknown value maybe for data-simple');
  });

  test('reads required values', () => {
    expect(
      retrieveSettings(createRoot({ 'data-required': 'true' })).required
    ).toBe(true);
    expect(
      retrieveSettings(createRoot({ 'data-required': 'Topic,Foo' })).required
    ).toEqual(['Topic']);
    expect(warn).toHaveBeenCalledWith('Unknown type Foo in required list');
  });

  test('reads enabled providers', () => {
    const settings = retrieveSettings(
      createRoot({
        'data-provider-lobid-enabled': 'true',
        'data-provider-lobid-label': 'Lobid GND',
        'data-provider-lobid-base-url': 'https://lobid.example/search',
        'data-provider-dante-enabled': 'true',
        'data-provider-dante-type': 'dante',
        'data-provider-dante-vocabulary': 'bk|ddc',
        'data-provider-off-enabled': 'false',
        'data-provider-off-type': 'dante',
        'data-provider-broken': 'x',
      })
    );

    expect(settings.providers).toEqual([
      {
        id: 'lobid',
        type: 'lobid',
        label: 'Lobid GND',
        config: { baseUrl: 'https://lobid.example/search' },
      },
      {
        id: 'dante',
        type: 'dante',
        label: 'dante',
        config: { vocabulary: 'bk|ddc' },
      },
    ]);
    expect(warn).toHaveBeenCalledWith(
      'Attribute "data-provider-broken" does not match data-provider-<id>-<property>, skipping.'
    );
  });

  test('fails without container', () => {
    expect(() => retrieveSettings(document.createElement('div'))).toThrow(
      'Could not find subjectXML input'
    );
  });
});
