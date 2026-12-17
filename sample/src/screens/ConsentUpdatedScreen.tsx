import * as React from 'react';
import { Button, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Usercentrics, UsercentricsConsentType, UsercentricsServiceConsent } from '../../../src/index';

export const ConsentUpdatedScreen = () => {
    const [eventCount, setEventCount] = React.useState<number>(0);
    const [lastEvent, setLastEvent] = React.useState<string>('No events yet');

    React.useEffect(() => {
        const subscription = Usercentrics.onConsentUpdated((consents: UsercentricsServiceConsent[]) => {
            setEventCount(count => count + 1);
            setLastEvent(
                `${consents.length} consents\n` +
                    consents.map(consent => `${consent.templateId}: ${consent.status}`).join('\n'),
            );
        });

        return () => {
            subscription.remove();
        };
    }, []);

    // The answer of the user in the banner fires the event
    const showFirstLayer = async () => {
        await Usercentrics.status();
        await Usercentrics.showFirstLayer();
    };

    // A change made with the API fires the event too: saveDecisions flips the first service that is not essential
    const saveDecisions = async () => {
        await Usercentrics.status();
        const consents = await Usercentrics.getConsents();
        const consent = consents.find(item => !item.isEssential);
        if (!consent) {
            setLastEvent('No service to change: all the services are essential');
            return;
        }

        await Usercentrics.saveDecisions(
            [{ serviceId: consent.templateId, consent: !consent.status }],
            UsercentricsConsentType.explicit,
        );
    };

    return (
        <ScrollView contentContainerStyle={styles.container}>
            <Text style={styles.title}>Consent Updated</Text>

            <Button title="Show First Layer" onPress={showFirstLayer} />
            <Button title="Save Decisions (flip the first service)" onPress={saveDecisions} />

            <View style={styles.block}>
                <Text style={styles.label}>onConsentUpdated events received: {eventCount}</Text>
                <Text style={styles.label}>Last onConsentUpdated event</Text>
                <Text style={styles.mono}>{lastEvent}</Text>
            </View>
        </ScrollView>
    );
};

const styles = StyleSheet.create({
    container: {
        padding: 16,
        gap: 12,
    },
    title: {
        fontSize: 20,
        fontWeight: '600',
    },
    block: {
        borderWidth: 1,
        borderColor: '#ddd',
        borderRadius: 8,
        padding: 12,
    },
    label: {
        fontWeight: '600',
        marginBottom: 8,
    },
    mono: {
        fontFamily: 'Courier',
        fontSize: 12,
    },
});
